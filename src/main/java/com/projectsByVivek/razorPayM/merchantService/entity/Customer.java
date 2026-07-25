package com.projectsByVivek.razorPayM.merchantService.entity;

import com.projectsByVivek.razorPayM.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "customer", indexes = {
        @Index(name = "idx_customer_merchant_id", columnList = "merchant_id"),
        @Index(name = "idx_customer_email", columnList = "email")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Customer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchantId",nullable = false)
    private Merchant merchant;

    @Column(length = 255,nullable = false)
    private String name;

    @Column(length = 255)
    private String email;

    @Column(length = 13)
    private String phoneNumber;

    @Column(length = 35)
    private String gstId;

    private LocalDateTime deletedAt;
}
