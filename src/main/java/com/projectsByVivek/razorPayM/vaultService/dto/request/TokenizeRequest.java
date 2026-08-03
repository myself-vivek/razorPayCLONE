package com.projectsByVivek.razorPayM.vaultService.dto.request;

import com.projectsByVivek.razorPayM.common.annotations.ValidCardExpiry;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.LuhnCheck;

import java.util.UUID;

@ValidCardExpiry
public record TokenizeRequest (
        @NotBlank(message = "Card number can't be blank")
        @LuhnCheck(message = "Enter a valid card number")
        @Pattern(regexp = "^[0-9]{13,19}$", message = "Card number is invalid")
        String pan,

        @NotBlank(message = "CVV required")
        @Pattern(regexp = "^[0-9][3,4]$", message = "Invalid CVV")
        String cvv,

        @NotNull(message = "Expiry month needed")
        @Min(value = 1, message = "Expiry month must be in between 1-12")
        @Max(value = 12, message = "Expiry month must be in between 1-12")
        Integer expiryMonth,

        @NotNull(message = "Expiry year needed")
        @Min(value = 2000, message = "Invalid expiry year")
        Integer expiryYear,
        UUID customerId,

        @NotBlank(message = "Name required")
        @Size(min = 3, message = "Name should be 3 character long")
        String cardHolderName
){
}
