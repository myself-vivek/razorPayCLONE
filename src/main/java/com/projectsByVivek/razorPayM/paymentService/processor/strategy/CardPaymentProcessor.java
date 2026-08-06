package com.projectsByVivek.razorPayM.paymentService.processor.strategy;

import com.projectsByVivek.razorPayM.common.util.RandomizerUtil;
import com.projectsByVivek.razorPayM.paymentService.processor.PaymentProcessor;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcesserResponse;
import com.projectsByVivek.razorPayM.paymentService.processor.dto.PaymentProcessorRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CardPaymentProcessor implements PaymentProcessor {

    public static final String PAN_CARD_DECLINE = "4000000000000002";
    public static final String PAN_CARD_EXPIRED = "4000000000000062";

    @Override
    public PaymentProcesserResponse charge(PaymentProcessorRequest request) {

        String pan = request.pan();

        if(PAN_CARD_DECLINE.equals(pan)){
            log.warn("Card decline");
            return new PaymentProcesserResponse.failed("CARD_DECLINE", "CARD decline by bank");
        }
        if(PAN_CARD_EXPIRED.equals(pan)){
            log.warn("CARD expired");
            return new PaymentProcesserResponse.failed("CARD_EXPIRED","CARD expired");
        }
        String processorRef = "CARD_PROCESSER"+ RandomizerUtil.randomBase64(16);

        return new PaymentProcesserResponse.pending(processorRef);
    }
}
