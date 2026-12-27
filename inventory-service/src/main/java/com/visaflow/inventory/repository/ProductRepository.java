package com.visaflow.inventory.repository;

import com.visaflow.inventory.entity.ProductEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {
    Optional<ProductEntity> findByProductCode(String productCode);
    boolean existsByProductCode(String productCode);
}
