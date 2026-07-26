package com.projectsByVivek.razorPayM.paymentService.gateway;

import com.projectsByVivek.razorPayM.common.enums.PaymentMethod;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class PaymentGatewayRouter {

    private final Map<PaymentMethod, PaymentAdapter> paymentAdapter;

    public void initiate(PaymentRequest request){
        PaymentAdapter adapter = paymentAdapter.get(request.method());
        if(adapter == null){
            throw new IllegalArgumentException("No payment adapter register for method : "+request.method());
        }
        adapter.initiate(request);
    }
}
