package com.projectsByVivek.razorPayM.merchantService.dto.request;

import com.projectsByVivek.razorPayM.common.enums.BusinessType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MerchantSignupRequest(

        @NotBlank(message = "Name not provided")
        @Size(max = 65,message = "Way too long name")
        String name,

        @Email(message = "Not a valid Email")
        @NotNull(message = "email required")
        String email,

        @NotNull(message = "Password required")
        @Size(min = 10, message = "very short password")
        String password,


        @Size(max = 55, message = "Way to long Business name")
        String businessName,

        BusinessType businessType
) {
}
