package com.projectsByVivek.razorPayM.merchantService.mapper;

import com.projectsByVivek.razorPayM.merchantService.dto.response.WebhookConfigResponse;
import com.projectsByVivek.razorPayM.merchantService.entity.MerchantWebhookConfig;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WebhookConfigMapper {

    @Mapping(target = "webhookSecret", source = "rawSecret")
    WebhookConfigResponse toResponse(MerchantWebhookConfig merchantWebhookConfig, String rawSecret);
}
