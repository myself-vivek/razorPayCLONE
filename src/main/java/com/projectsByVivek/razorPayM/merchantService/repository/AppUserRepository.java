package com.projectsByVivek.razorPayM.merchantService.repository;

import com.projectsByVivek.razorPayM.merchantService.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
}
