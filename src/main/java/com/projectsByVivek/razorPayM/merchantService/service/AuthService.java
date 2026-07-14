package com.projectsByVivek.razorPayM.merchantService.service;

import com.projectsByVivek.razorPayM.merchantService.dto.request.MerchantSignupRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.MerchantResponse;

public interface AuthService {
    MerchantResponse signup(MerchantSignupRequest request);
}
