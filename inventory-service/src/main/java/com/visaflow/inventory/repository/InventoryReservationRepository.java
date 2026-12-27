package com.visaflow.inventory.repository;

import com.visaflow.inventory.entity.InventoryReservationEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservationEntity, UUID> {
}
