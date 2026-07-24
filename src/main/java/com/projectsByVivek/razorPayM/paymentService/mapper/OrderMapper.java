package com.projectsByVivek.razorPayM.paymentService.mapper;

import com.projectsByVivek.razorPayM.paymentService.dto.response.OrderResponse;
import com.projectsByVivek.razorPayM.paymentService.entity.OrderRecord;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    OrderResponse toResponse(OrderRecord orderRecord);
}
