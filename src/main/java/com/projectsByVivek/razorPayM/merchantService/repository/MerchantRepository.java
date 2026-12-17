package com.projectsByVivek.razorPayM.merchantService.repository;

import com.projectsByVivek.razorPayM.common.enums.MerchantStatus;
import com.projectsByVivek.razorPayM.merchantService.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, UUID> {
    boolean existsByEmail(String email);

    List<Merchant> findByMerchantStatus(MerchantStatus merchantStatus);
}
