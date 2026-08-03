package com.projectsByVivek.razorPayM.vaultService.repository;

import com.projectsByVivek.razorPayM.vaultService.entity.CardToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CardTokenRepository extends JpaRepository<CardToken, UUID> {
}
