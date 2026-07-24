package com.projectsByVivek.razorPayM.paymentService.service;

import com.projectsByVivek.razorPayM.paymentService.dto.request.CreateOrderRequest;
import com.projectsByVivek.razorPayM.paymentService.dto.response.OrderResponse;
import com.projectsByVivek.razorPayM.paymentService.dto.response.PaymentResponse;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

public interface OrderService {


    OrderResponse create(UUID merchantId, CreateOrderRequest request);

    OrderResponse getById(UUID merchantId,UUID orderId);

    OrderResponse cancel(UUID merchantId,UUID orderId);

    List<PaymentResponse> listPayment(UUID merchantId,UUID orderId);
}
