package com.projectsByVivek.razorPayM.paymentService.service.impl;

import com.projectsByVivek.razorPayM.common.enums.EventAggregateType;
import com.projectsByVivek.razorPayM.common.enums.OrderStatus;
import com.projectsByVivek.razorPayM.common.enums.PaymentEvent;
import com.projectsByVivek.razorPayM.common.enums.PaymentStatus;
import com.projectsByVivek.razorPayM.common.exception.BusinessRuleViolationException;
import com.projectsByVivek.razorPayM.common.exception.ResourceNotFoundException;
import com.projectsByVivek.razorPayM.paymentService.dto.request.PaymentInitRequest;
import com.projectsByVivek.razorPayM.paymentService.dto.response.PaymentResponse;
import com.projectsByVivek.razorPayM.paymentService.entity.OrderRecord;
import com.projectsByVivek.razorPayM.paymentService.entity.Payment;
import com.projectsByVivek.razorPayM.paymentService.gateway.PaymentGatewayRouter;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentRequest;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentResult;
import com.projectsByVivek.razorPayM.paymentService.mapper.PaymentMapper;
import com.projectsByVivek.razorPayM.paymentService.outbox.EventPublisher;
import com.projectsByVivek.razorPayM.paymentService.repository.OrderRepository;
import com.projectsByVivek.razorPayM.paymentService.repository.PaymentRepository;
import com.projectsByVivek.razorPayM.paymentService.service.PaymentService;
import com.projectsByVivek.razorPayM.paymentService.stateMachine.PaymentTransitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentGatewayRouter paymentGatewayRouter;
    private final PaymentMapper paymentMapper;
    private final PaymentTransitionService paymentTransitionService;
    private final EventPublisher eventPublisher;


    @Override
    @Transactional
    public PaymentResponse initiate(UUID merchantId, PaymentInitRequest request) {

//        OrderRecord order = orderRepository.findByIdAndMerchantId(request.orderId(),merchantId)
//                .orElseThrow(()-> new ResourceNotFoundException("Order",request.orderId()));

        OrderRecord order = orderRepository.findByIdAndMerchantIdForUpdate(request.orderId(),merchantId)
                .orElseThrow(()-> new ResourceNotFoundException("Order",request.orderId()));


        if(order.getOrderStatus() != OrderStatus.CREATED && order.getOrderStatus() != OrderStatus.ATTEMPTED){
            throw new BusinessRuleViolationException("ORDER_NOT_PAYABLE",
                    "Order cannot accept payment in status "+ order.getOrderStatus());
        }

        order.setOrderStatus(OrderStatus.ATTEMPTED);
        order.setAttempts(order.getAttempts()+1);

        Payment payment = Payment.builder()
                .order(order)
                .merchantId(merchantId)
                .amount(order.getAmount())
                .paymentStatus(PaymentStatus.CREATED)
                .paymentMethod(request.method())
                .idempotencyKey(UUID.randomUUID().toString())
                .methodDetails(request.methodDetails())
                .build();
        payment = paymentRepository.save(payment);

        PaymentRequest paymentRequest = new PaymentRequest(
                payment.getId(),
                request.orderId(),
                merchantId,
                order.getAmount(),
                request.method(),
                request.methodDetails()
                );
        paymentTransitionService.apply(payment,PaymentEvent.AUTHORIZE_ATTEMPT);
        PaymentResult result = paymentGatewayRouter.initiate(paymentRequest);

        switch (result) {
            case PaymentResult.Pending pending -> payment.setProcessorReference(pending.registrationRef());

            case PaymentResult.Failed failure -> {

                paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAILURE);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.errorDescription());
            }
            case PaymentResult.Success success ->{
                log.warn("Invalid state");
                return null;
            }
        }
        payment = paymentRepository.save(payment);
        order = orderRepository.save(order);

        eventPublisher.publish(EventAggregateType.ORDER, payment.getId(), "PAYMENT_CREATED",
                Map.of( "orderId", order.getId().toString(),
                        "paymentId", payment.getId().toString(),
                        "merchantId", merchantId.toString(),
                        "paymentStatus", payment.getPaymentStatus().name(),
                        "amountUnits", order.getAmount().getAmountUnits(),
                        "amountCurrent", order.getAmount().getCurrency(),
                        "paymentMethod", payment.getPaymentMethod()
                )
        );

        return paymentMapper.toResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {
//        Payment payment = paymentRepository.findByIdAndMerchantId(paymentId,merchantId)
//                .orElseThrow(()->new ResourceNotFoundException("Payment",paymentId));

        Payment payment = paymentRepository.findByIdAndMerchantIdForUpdate(paymentId,merchantId)
                .orElseThrow(()->new ResourceNotFoundException("Payment",paymentId));

        paymentTransitionService.apply(payment,PaymentEvent.CAPTURE_REQUEST);

        PaymentResult paymentResult = paymentGatewayRouter.capture(payment.getPaymentMethod(),paymentId);

        if(paymentResult instanceof PaymentResult.Success success){

            paymentTransitionService.apply(payment,PaymentEvent.CAPTURE_SUCCESS);
            payment.setCaptureAt(LocalDateTime.now());
            log.info("Payment capture, paymentId: {}",paymentId);

        } else if (paymentResult instanceof PaymentResult.Failed failed) {   // TODO: optimise this
            paymentTransitionService.apply(payment,PaymentEvent.CAPTURE_FAILURE);
            payment.setErrorCode(failed.errorCode());
            payment.setErrorDescription(failed.errorDescription());
            log.warn("Payment capture failed, paymentId: {}",paymentId);
        }

        payment = paymentRepository.save(payment);


        eventPublisher.publish(EventAggregateType.ORDER, payment.getId(), "PAYMENT_STATUS_CHANGED",
                Map.of( "orderId", payment.getOrder().getId().toString(),
                        "paymentId", payment.getId().toString(),
                        "merchantId", merchantId.toString(),
                        "paymentStatus", payment.getPaymentStatus().name(),
                        "amountUnits", payment.getAmount().getAmountUnits(),
                        "amountCurrent", payment.getAmount().getCurrency(),
                        "paymentMethod", payment.getPaymentMethod()
                )
        );

        return paymentMapper.toResponse(payment);
    }

    @Override
    @Transactional
    public void resolveAuthorization
            (UUID id, boolean approve, String bankRef, String errorCode, String errorDescription) {
//        Payment payment = paymentRepository.findById(id).orElseThrow(
//                ()-> new ResourceNotFoundException("Payment",id));

        Payment payment = paymentRepository.findByIdForUpdate(id).orElseThrow(
                ()-> new ResourceNotFoundException("Payment",id));

        if (payment.getPaymentStatus() != PaymentStatus.AUTHORIZING){
            log.warn("Payment is not in AUTHORIZING state, " +
                    "paymentId: {} PaymentStatus: {}",id,payment.getPaymentStatus());
            return;
        }
        OrderRecord orderRecord = payment.getOrder();

        if(approve){
            paymentTransitionService.apply(payment,PaymentEvent.AUTHORIZE_SUCCESS);
            payment.setBankReference(bankRef);
            payment.setAuthorizedAt(LocalDateTime.now());

            // Auto capture
            paymentTransitionService.apply(payment,PaymentEvent.CAPTURE_REQUEST);
            PaymentResult captureResult = paymentGatewayRouter.capture(payment.getPaymentMethod(),id);

            if(captureResult instanceof PaymentResult.Success success){
                paymentTransitionService.apply(payment,PaymentEvent.CAPTURE_SUCCESS);
                payment.setCaptureAt(LocalDateTime.now());
                orderRecord.setOrderStatus(OrderStatus.PAID);

            } else if(captureResult instanceof PaymentResult.Failed failed) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAILURE);
                payment.setErrorCode(failed.errorCode());
                payment.setErrorDescription(failed.errorDescription());
            }

        } else {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAILURE);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);
        }
        paymentRepository.save(payment);
        orderRepository.save(orderRecord);



        eventPublisher.publish(EventAggregateType.ORDER, payment.getId(), "PAYMENT_STATUS_CHANGED",
                Map.of( "orderId", payment.getOrder().getId().toString(),
                        "paymentId", payment.getId().toString(),
                        "merchantId", payment.getMerchantId().toString(),
                        "paymentStatus", payment.getPaymentStatus().name(),
                        "amountUnits", payment.getAmount().getAmountUnits(),
                        "amountCurrent", payment.getAmount().getCurrency(),
                        "paymentMethod", payment.getPaymentMethod()
                )
        );
    }
}
