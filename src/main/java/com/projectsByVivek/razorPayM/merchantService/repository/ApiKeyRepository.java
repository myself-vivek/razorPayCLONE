package com.projectsByVivek.razorPayM.merchantService.repository;

import com.projectsByVivek.razorPayM.merchantService.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {
}
