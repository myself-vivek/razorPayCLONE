package com.projectsByVivek.razorPayM.vaultService.repository;

import com.projectsByVivek.razorPayM.vaultService.entity.VaultCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VaultCardRepository extends JpaRepository<VaultCard, UUID> {
}
