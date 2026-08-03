package com.projectsByVivek.razorPayM.common.annotations;

import com.projectsByVivek.razorPayM.common.annotations.validator.CardExpiryValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CardExpiryValidator.class)
public @interface ValidCardExpiry {

    String message() default "Card has expired";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
