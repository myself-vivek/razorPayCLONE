package com.projectsByVivek.razorPayM.paymentService.service;

import com.projectsByVivek.razorPayM.paymentService.dto.request.CreateOrderRequest;
import com.projectsByVivek.razorPayM.paymentService.dto.response.OrderResponse;
import jakarta.validation.Valid;

import java.util.UUID;

public interface OrderService {


    OrderResponse create(UUID merchantId, CreateOrderRequest request);
}
