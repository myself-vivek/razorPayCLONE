package com.projectsByVivek.razorPayM.paymentService.gateway;

import com.projectsByVivek.razorPayM.common.enums.PaymentMethod;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentRequest;
import com.projectsByVivek.razorPayM.paymentService.gateway.dto.PaymentResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PaymentGatewayRouter {

    private final Map<PaymentMethod, PaymentAdapter> paymentAdapter;

    public PaymentResult initiate(PaymentRequest request){
        PaymentAdapter adapter = paymentAdapter.get(request.method());
        if(adapter == null){
            throw new IllegalArgumentException("No payment adapter register for method : "+request.method());
        }
        return adapter.initiate(request);
    }

    public PaymentResult capture(PaymentMethod method, UUID paymentId) {
        PaymentAdapter adapter = paymentAdapter.get(method);
        if(adapter == null){
            throw new IllegalArgumentException("No payment adapter register for method : "+method);
        }
        return adapter.capture(paymentId);
    }
}
