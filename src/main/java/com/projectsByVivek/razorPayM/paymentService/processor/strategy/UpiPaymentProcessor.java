package com.projectsByVivek.razorPayM.paymentService.processor.strategy;

import com.projectsByVivek.razorPayM.common.util.RandomizerUtil;
import com.projectsByVivek.razorPayM.paymentService.processor.PaymentProcessor;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcesserResponse;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcessorRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UpiPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcesserResponse charge(PaymentProcessorRequest request) {
        final String VPA_CODE_FAIL = "fail@ok";

        String bankCode = request.methodDetails() != null ?
                request.methodDetails().get("VPA").toString() : null;

        if(VPA_CODE_FAIL.equals(bankCode)){
            return new PaymentProcesserResponse.failed("UPI_REJECTED",
                    "Bank rejected the transaction registration"
            );
        }

        String processorRef = "UPI_PROCESSER"+ RandomizerUtil.randomBase64(16);

        return new PaymentProcesserResponse.pending(processorRef);
    }
}
