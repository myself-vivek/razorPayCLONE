package com.projectsByVivek.razorPayM.paymentService.config;

import com.projectsByVivek.razorPayM.common.enums.PaymentMethod;
import com.projectsByVivek.razorPayM.paymentService.processor.PaymentProcessor;
import com.projectsByVivek.razorPayM.paymentService.processor.strategy.CardPaymentProcessor;
import com.projectsByVivek.razorPayM.paymentService.processor.strategy.NetBankingPaymentProcessor;
import com.projectsByVivek.razorPayM.paymentService.processor.strategy.UpiPaymentProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentProcessorConfig {

    @Bean
    public Map<PaymentMethod, PaymentProcessor> paymentProcessorMap(){
        return Map.of(
                PaymentMethod.CARD, new CardPaymentProcessor(),
                PaymentMethod.UPI, new UpiPaymentProcessor(),
                PaymentMethod.NETBANKING, new NetBankingPaymentProcessor()
        );
    }
}
