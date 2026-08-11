package com.projectsByVivek.razorPayM.merchantService.service;

import com.projectsByVivek.razorPayM.merchantService.dto.request.MerchantLoginRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.request.MerchantSignupRequest;
import com.projectsByVivek.razorPayM.merchantService.dto.response.MerchantLoginResponse;
import com.projectsByVivek.razorPayM.merchantService.dto.response.MerchantSignupResponse;
import jakarta.validation.Valid;

public interface AuthService {
    MerchantSignupResponse signup(MerchantSignupRequest request);

    MerchantLoginResponse login(MerchantLoginRequest request);
}
