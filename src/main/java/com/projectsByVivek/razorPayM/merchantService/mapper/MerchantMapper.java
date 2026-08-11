package com.projectsByVivek.razorPayM.merchantService.mapper;

import com.projectsByVivek.razorPayM.merchantService.dto.request.MerchantSignupRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.MerchantSignupResponse;
import com.projectsByVivek.razorPayM.merchantService.entity.Merchant;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MerchantMapper {

    Merchant toEntityFromSignupRequest(MerchantSignupRequest request);

    MerchantSignupResponse toResponse(Merchant merchant);
}
