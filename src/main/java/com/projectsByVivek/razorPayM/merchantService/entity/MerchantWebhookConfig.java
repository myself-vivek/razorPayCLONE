package com.projectsByVivek.razorPayM.merchantService.entity;

import com.projectsByVivek.razorPayM.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "merchant_webhook_config", indexes = {
        @Index(name = "idx_merchant_webhook_id", columnList = "merchant_id, enable")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MerchantWebhookConfig extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "merchant_id",nullable = false)
    private Merchant merchant;

    @Column(nullable = false,length = 500)
    private String targetUrl;

    @Column(nullable = false)
    private String webhookSecret;

    @Column(nullable = false)
    private Boolean enable = true;

    @Column(length = 255)
    private String eventType;

    public boolean isSubscribedTo(String eventType){
        if(eventType == null || eventType.isBlank()){
            return true;
        }
        for(String type : eventType.split(",")){
            String trimmed = type.trim();
            if(trimmed.equalsIgnoreCase("All") || trimmed.equalsIgnoreCase(eventType)){
                return true;
            }
        }
        return false;
    }
}
