package com.projectsByVivek.razorPayM.common.annotations.validator;

import com.projectsByVivek.razorPayM.common.annotations.ValidCardExpiry;
import com.projectsByVivek.razorPayM.vaultService.dto.request.TokenizeRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.YearMonth;

public class CardExpiryValidator implements ConstraintValidator<ValidCardExpiry, TokenizeRequest> {
    @Override
    public boolean isValid(TokenizeRequest card, ConstraintValidatorContext context) {
        if(card == null || card.expiryMonth() == null || card.expiryYear() == null){
            return true;
        }

        YearMonth currentMonth = YearMonth.now();
        YearMonth cardExpiry = YearMonth.of(card.expiryYear(), card.expiryMonth());

        return !cardExpiry.isBefore(currentMonth);
    }
}
