package com.projectsByVivek.razorPayM.paymentService.gateway.adapters;

import com.projectsByVivek.razorPayM.paymentService.gateway.PaymentAdapter;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentRequest;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentResult;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcesserResponse;
import com.projectsByVivek.razorPayM.vaultService.service.VaultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CardPaymentAdapter implements PaymentAdapter {

    private final VaultService vaultService;

    @Override
    public PaymentResult initiate(PaymentRequest request) {

        String token = (String) request.methodDetails().get("token");

        PaymentProcesserResponse paymentProcesserResponse = vaultService.charge(
                 request.paymentId(), token, request.amount(), request.methodDetails()
        );

        return switch (paymentProcesserResponse){
            case PaymentProcesserResponse.success success -> new PaymentResult.Success(success.bankReference());

            case PaymentProcesserResponse.failed failed -> new PaymentResult.Failed(failed.errorCode(), failed.errorDescription());

            case PaymentProcesserResponse.pending pending -> new PaymentResult.Pending(pending.processerReference());

        };
    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return new PaymentResult.Success("CARD_REF");
    }
}
