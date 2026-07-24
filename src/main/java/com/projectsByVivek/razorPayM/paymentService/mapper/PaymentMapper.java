package com.projectsByVivek.razorPayM.paymentService.mapper;

import com.projectsByVivek.razorPayM.paymentService.dto.response.PaymentResponse;
import com.projectsByVivek.razorPayM.paymentService.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

    @Mapping(target = "orderId", source = "order.id")
    PaymentResponse toResponse(Payment payment);


    List<PaymentResponse> toResponseList(List<Payment> paymentList);
}
