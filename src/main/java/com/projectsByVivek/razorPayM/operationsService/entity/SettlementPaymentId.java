package com.projectsByVivek.razorPayM.operationsService.entity;

import com.projectsByVivek.razorPayM.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SettlementPaymentId {

    @Column(name = "settlement_id")
    private UUID settlementId;

    @Column(name = "payment_id")
    private UUID paymentId;

}
