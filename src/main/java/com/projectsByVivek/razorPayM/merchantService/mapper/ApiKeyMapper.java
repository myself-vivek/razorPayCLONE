package com.projectsByVivek.razorPayM.merchantService.mapper;

import com.projectsByVivek.razorPayM.merchantService.cache.ApiKeyCacheEntry;
import com.projectsByVivek.razorPayM.merchantService.dto.response.ApiKeyCreateResponse;
import com.projectsByVivek.razorPayM.merchantService.dto.response.ApiKeyResponse;
import com.projectsByVivek.razorPayM.merchantService.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ApiKeyMapper {

    ApiKeyCreateResponse toCreateResponse(ApiKey apiKey);

    List<ApiKeyResponse> toResponseList(List<ApiKey> apiKeyList);

    @Mapping(target = "merchantId", source = "merchant.id")
    ApiKeyCacheEntry toCacheEntry(ApiKey apiKey);
}
