package com.projectsByVivek.razorPayM.paymentService.processor.dto;

public sealed interface PaymentProcesserResponse permits
        PaymentProcesserResponse.pending,
        PaymentProcesserResponse.success,
        PaymentProcesserResponse.failed {

    record pending(String processerReference) implements PaymentProcesserResponse {}

    record success(String processerReference, String bankReference) implements PaymentProcesserResponse {}

    record failed(String errorCode, String errorDescription)implements PaymentProcesserResponse {}


}
