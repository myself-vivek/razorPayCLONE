package com.projectsByVivek.razorPayM.paymentService.config;

import com.projectsByVivek.razorPayM.common.enums.PaymentMethod;
import com.projectsByVivek.razorPayM.paymentService.gateway.PaymentAdapter;
import com.projectsByVivek.razorPayM.paymentService.gateway.adapters.CardPaymentAdapter;
import com.projectsByVivek.razorPayM.paymentService.gateway.adapters.NetBankingAdapter;
import com.projectsByVivek.razorPayM.paymentService.gateway.adapters.UpiPaymentAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class PaymentAdapterConfig {

    @Bean
    public Map<PaymentMethod, PaymentAdapter> paymentAdapterMap(){
        return Map.of(
                PaymentMethod.CARD, new CardPaymentAdapter(),
                PaymentMethod.UPI, new UpiPaymentAdapter(),
                PaymentMethod.NETBANKING, new NetBankingAdapter()
        );
    }
}
