package com.projectsByVivek.razorPayM.paymentService.gateway.adapters;

import com.projectsByVivek.razorPayM.common.enums.PaymentMethod;
import com.projectsByVivek.razorPayM.paymentService.gateway.PaymentAdapter;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentRequest;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentResult;
import com.projectsByVivek.razorPayM.paymentService.processor.PaymentProcessorRouter;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcesserResponse;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcessorRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class NetBankingAdapter implements PaymentAdapter {

    private final PaymentProcessorRouter paymentProcessorRouter;

    @Override
    public PaymentResult initiate(PaymentRequest request) {

        log.info("Initiated Payment with NetBankingAdapter, PaymentId: {}",request.paymentId());

        try {


            PaymentProcessorRequest paymentProcessorRequest =
                    PaymentProcessorRequest.nonCard(
                            request.paymentId(),
                            PaymentMethod.NETBANKING,
                            request.amount(),
                            request.methodDetails()
                    );

            PaymentProcesserResponse paymentProcesserResponse =
                    paymentProcessorRouter.charge(paymentProcessorRequest);


            return switch (paymentProcesserResponse) {
                case PaymentProcesserResponse.failed failed ->
                        new PaymentResult.Failed(failed.errorCode(), failed.errorDescription());

                case PaymentProcesserResponse.pending pending ->
                        new PaymentResult.Pending(pending.processerReference());

                case PaymentProcesserResponse.success success -> new PaymentResult.Success(success.bankReference());
            };
        } catch (Exception e){
            log.warn("Net-Banking failed with payment Id: {}",request.paymentId());

            return new PaymentResult.Failed("NBK_FAILED",e.getMessage());
        }
    }

    @Override
    public PaymentResult capture(UUID paymentId) {
        return new PaymentResult.Success("NBK_REF");
    }
}
