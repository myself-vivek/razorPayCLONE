package com.projectsByVivek.razorPayM.paymentService.processor.strategy;

import com.projectsByVivek.razorPayM.common.util.RandomizerUtil;
import com.projectsByVivek.razorPayM.paymentService.processor.PaymentProcessor;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcesserResponse;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcessorRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NetBankingPaymentProcessor implements PaymentProcessor {
    @Override
    public PaymentProcesserResponse charge(PaymentProcessorRequest request) {

        final String BANK_CODE_FAIL = "BANK_CODE_FAIL";

        String bankCode = request.methodDetails() != null ?
                request.methodDetails().get("BANK").toString() : null;

        if(BANK_CODE_FAIL.equals(bankCode)){
            return new PaymentProcesserResponse.failed("BANK_REJECTED",
                    "Bank rejected the transaction registration"
                    );
        }

        String processorRef = "NBK_PROCESSER"+ RandomizerUtil.randomBase64(16);

      //  String redirectRef = "https://REDIRECT_BANK.com" +processorRef;

        return new PaymentProcesserResponse.pending(processorRef);
    }
}
