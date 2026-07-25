package com.projectsByVivek.razorPayM.merchantService.entity;

import com.projectsByVivek.razorPayM.common.entity.BaseEntity;
import com.projectsByVivek.razorPayM.common.enums.BusinessType;
import com.projectsByVivek.razorPayM.common.enums.MerchantStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "merchant", indexes = {
        @Index(name = "idx_merchant_status", columnList = "merchant_status")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Merchant extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,length = 255)
    private String name;

    @Column(unique = true,nullable = false)
    private String email;

    @Column(length = 13)
    private String contactNumber;

    @Column(length = 255)
    private String businessName;

    @Enumerated(EnumType.STRING)
    private BusinessType businessType;

    @Column(length = 255)
    private String websiteUrl;

    @Enumerated(EnumType.STRING)
    private MerchantStatus merchantStatus = MerchantStatus.PENDING_KYC;

    @Column(length = 35)
    private String gstId;

    @Column(length = 10)
    private String panId;

    @Column(length = 20)
    private String settlementBankAccount;

    @Column(length = 11)
    private String settlementBankIfsc;

    @Column(length = 255)
    private String settlementBankAccountHolderName;


}
