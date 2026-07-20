package com.projectsByVivek.razorPayM.paymentService.controller;

import com.projectsByVivek.razorPayM.paymentService.dto.request.CreateOrderRequest;
import com.projectsByVivek.razorPayM.paymentService.dto.response.OrderResponse;
import com.projectsByVivek.razorPayM.paymentService.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    UUID dummyMerchantId =UUID.fromString("770ab1be-71a7-4834-80d7-e05300309873"); // TODO

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> create(@RequestBody @Valid CreateOrderRequest request){

        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(dummyMerchantId,request));

    }
}
