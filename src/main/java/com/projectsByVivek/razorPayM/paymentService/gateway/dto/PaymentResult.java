package com.projectsByVivek.razorPayM.paymentService.gateway.dto;

public sealed interface PaymentResult permits PaymentResult.Pending,PaymentResult.Failed{

    record Pending(String registrationRef) implements PaymentResult{}

    record Failed(String errorCode,String errorDescription) implements PaymentResult{}


}
