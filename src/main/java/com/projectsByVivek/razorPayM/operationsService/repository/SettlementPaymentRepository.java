package com.projectsByVivek.razorPayM.operationsService.repository;

import com.projectsByVivek.razorPayM.operationsService.entity.SettlementPayment;
import com.projectsByVivek.razorPayM.operationsService.entity.SettlementPaymentId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SettlementPaymentRepository extends JpaRepository<SettlementPayment, SettlementPaymentId> {
}
