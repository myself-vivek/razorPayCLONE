package com.projectsByVivek.razorPayM.paymentService.dto.request;

import com.projectsByVivek.razorPayM.common.entity.Money;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Map;

public record CreateOrderRequest(

        @NotNull(message = "Amount needed")
        Money amount,

        @Size(max = 155)
        String receipt,  // order id

        Map<String,Object> notes,

        LocalDateTime expiresAt,

        @Valid
        CustomerDetails customer

) {
        public record CustomerDetails(
                @Size(max = 200)
                String name,

                @Email
                @Size(max = 200)
                String email,

                @Size(max = 13)
                String phone
        ) {}
}
