package com.projectsByVivek.razorPayM.operationsService.repository;

import com.projectsByVivek.razorPayM.common.enums.SettlementStatus;
import com.projectsByVivek.razorPayM.operationsService.entity.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SettlementRepository extends JpaRepository<Settlement, UUID> {
    List<Settlement> findBySettlementStatus(SettlementStatus settlementStatus);
}
