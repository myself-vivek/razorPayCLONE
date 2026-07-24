package com.projectsByVivek.razorPayM.paymentService.repository;

import com.projectsByVivek.razorPayM.paymentService.dto.response.OrderResponse;
import com.projectsByVivek.razorPayM.paymentService.entity.OrderRecord;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderRecord, UUID> {

    boolean existsByMerchantIdAndReceipt(UUID merchantId, @Size(max = 155) String receipt);

    Optional<OrderRecord> findByIdAndMerchantId(UUID orderId, UUID merchantId);
}
