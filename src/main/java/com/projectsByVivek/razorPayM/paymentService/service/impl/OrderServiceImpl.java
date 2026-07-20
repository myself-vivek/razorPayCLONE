package com.projectsByVivek.razorPayM.paymentService.service.impl;

import com.projectsByVivek.razorPayM.common.enums.OrderStatus;
import com.projectsByVivek.razorPayM.common.exception.DuplicateResourceException;
import com.projectsByVivek.razorPayM.paymentService.dto.request.CreateOrderRequest;
import com.projectsByVivek.razorPayM.paymentService.dto.response.OrderResponse;
import com.projectsByVivek.razorPayM.paymentService.entity.OrderRecord;
import com.projectsByVivek.razorPayM.paymentService.repository.OrderRepository;
import com.projectsByVivek.razorPayM.paymentService.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Value("${payment.order.default.order-expiry-minutes:30}")
    private int defaultOrderExpiryMinutes;

    private final OrderRepository orderRepository;

    @Override
    public OrderResponse create(UUID merchantId, CreateOrderRequest request) {

        if(orderRepository.existsByMerchantIdAndReceipt(merchantId,request.receipt())){
            throw new DuplicateResourceException(
                    "ORDER_RECEIPT_DUPLICATE","Order with receipt already exits "+request.receipt());
        }
        OrderRecord orderRecord = OrderRecord.builder()
                .receipt(request.receipt())
                .money(request.amount())
                .notes(request.notes())
                .merchantId(merchantId)
                .orderStatus(OrderStatus.CREATED)
                .expireAt(request.expiresAt() != null ?
                        request.expiresAt() : LocalDateTime.now().plusMinutes(defaultOrderExpiryMinutes))
                .build();

        orderRecord = orderRepository.save(orderRecord);


        // Kafka send
        return new OrderResponse(orderRecord.getId(),
                orderRecord.getMerchantId(),
                orderRecord.getReceipt(),
                orderRecord.getMoney(),
                orderRecord.getOrderStatus(),
                orderRecord.getAttempts(),
                orderRecord.getNotes(),
                orderRecord.getExpireAt()
                ,null
                );
    }
}
