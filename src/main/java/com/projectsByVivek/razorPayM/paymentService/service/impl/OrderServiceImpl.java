package com.projectsByVivek.razorPayM.paymentService.service.impl;

import com.projectsByVivek.razorPayM.common.enums.EventAggregateType;
import com.projectsByVivek.razorPayM.common.enums.OrderStatus;
import com.projectsByVivek.razorPayM.common.exception.BusinessRuleViolationException;
import com.projectsByVivek.razorPayM.common.exception.DuplicateResourceException;
import com.projectsByVivek.razorPayM.common.exception.ResourceNotFoundException;
import com.projectsByVivek.razorPayM.merchantService.service.CustomerService;
import com.projectsByVivek.razorPayM.paymentService.dto.request.CreateOrderRequest;
import com.projectsByVivek.razorPayM.paymentService.dto.response.OrderResponse;
import com.projectsByVivek.razorPayM.paymentService.dto.response.PaymentResponse;
import com.projectsByVivek.razorPayM.paymentService.entity.OrderRecord;
import com.projectsByVivek.razorPayM.paymentService.entity.Payment;
import com.projectsByVivek.razorPayM.paymentService.mapper.OrderMapper;
import com.projectsByVivek.razorPayM.paymentService.mapper.PaymentMapper;
import com.projectsByVivek.razorPayM.paymentService.outbox.EventPublisher;
import com.projectsByVivek.razorPayM.paymentService.repository.OrderRepository;
import com.projectsByVivek.razorPayM.paymentService.repository.OutboxEventRepository;
import com.projectsByVivek.razorPayM.paymentService.repository.PaymentRepository;
import com.projectsByVivek.razorPayM.paymentService.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    @Value("${payment.order.default.order-expiry-minutes:30}")
    private int defaultOrderExpiryMinutes;

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;
    private final CustomerService customerService;
    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public OrderResponse create(UUID merchantId, CreateOrderRequest request) {

        if(orderRepository.existsByMerchantIdAndReceipt(merchantId,request.receipt())){
            throw new DuplicateResourceException(
                    "ORDER_RECEIPT_DUPLICATE","Order with receipt already exits "+request.receipt());
        }

        UUID customerId = null;
        if(request.customer() != null){
            customerId = customerService.findOrCreate(
                    merchantId,
                    request.customer().email(),
                    request.customer().name(),
                    request.customer().phone()
            );
        }

        OrderRecord order = OrderRecord.builder()
                .receipt(request.receipt())
                .amount(request.amount())
                .notes(request.notes())
                .merchantId(merchantId)
                .customerId(customerId)
                .orderStatus(OrderStatus.CREATED)
                .expireAt(request.expiresAt() != null ?
                        request.expiresAt() : LocalDateTime.now().plusMinutes(defaultOrderExpiryMinutes))
                .build();

        order = orderRepository.save(order);


        // Kafka send
        eventPublisher.publish(EventAggregateType.ORDER, order.getId(), "ORDER_CREATED",
                Map.of( "orderId", order.getId().toString(),
                        "merchantId", merchantId.toString(),
                        "status", order.getOrderStatus().name(),
                        "amountUnits", order.getAmount().getAmountUnits(),
                        "amountCurrent", order.getAmount().getCurrency()
                        )
                );

        return orderMapper.toResponse(order);
    }

    @Override
    public OrderResponse getById(UUID merchantId, UUID orderId) {
        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId,merchantId)
                .orElseThrow(()-> new ResourceNotFoundException("Order",orderId));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancel(UUID merchantId, UUID orderId) {

        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId,merchantId)
                .orElseThrow(()-> new ResourceNotFoundException("Order",orderId));

        if(order.getOrderStatus() == OrderStatus.CANCELLED || order.getOrderStatus() == OrderStatus.PAID){
            throw new BusinessRuleViolationException("ORDER_CANNOT_CANCEL",
                    "Cannot cancel order with status "+order.getOrderStatus().name());
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        order = orderRepository.save(order);

        eventPublisher.publish(EventAggregateType.ORDER, order.getId(), "ORDER_CANCEL",
                Map.of( "orderId", order.getId().toString(),
                        "merchantId", merchantId.toString(),
                        "orderStatus", order.getOrderStatus().name(),
                        "amountUnits", order.getAmount().getAmountUnits(),
                        "amountCurrent", order.getAmount().getCurrency()
                )
        );

        return orderMapper.toResponse(order);
    }

    @Override
    public List<PaymentResponse> listPayment(UUID merchantId, UUID orderId) {

        OrderRecord order = orderRepository.findByIdAndMerchantId(orderId,merchantId)
                .orElseThrow(()-> new ResourceNotFoundException("Order",orderId));

        List<Payment> paymentList = paymentRepository.findByOrder_Id(order);


        return paymentMapper.toResponseList(paymentList);
    }
}
