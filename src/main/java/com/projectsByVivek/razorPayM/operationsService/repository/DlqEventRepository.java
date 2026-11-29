package com.projectsByVivek.razorPayM.operationsService.repository;

import com.projectsByVivek.razorPayM.operationsService.entity.DlqEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DlqEventRepository extends JpaRepository<DlqEvent, UUID> {
}
