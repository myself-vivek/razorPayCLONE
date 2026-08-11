package com.projectsByVivek.razorPayM.merchantService.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record MerchantLoginRequest (
        @Email @NotBlank
        String email,

        @NotBlank
        String password
){
}
