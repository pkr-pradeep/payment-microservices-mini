package com.visaflow.order.repository;

import com.visaflow.order.entity.OrderEntity;
import com.visaflow.contracts.PaymentStatus;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update OrderEntity o set o.status = :newStatus, o.updatedAt = :updatedAt "
            + "where o.id = :id and o.status = :expectedStatus")
    int updateStatusIfCurrent(
            @Param("id") UUID id,
            @Param("expectedStatus") PaymentStatus expectedStatus,
            @Param("newStatus") PaymentStatus newStatus,
            @Param("updatedAt") Instant updatedAt);
}
