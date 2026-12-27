package com.visaflow.issuer.repository;

import com.visaflow.issuer.entity.AccountBalanceEntity;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccountBalanceRepository extends JpaRepository<AccountBalanceEntity, UUID> {
    Optional<AccountBalanceEntity> findByAccount_Id(UUID accountId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    select b
    from AccountBalanceEntity b
    where b.account.id = :accountId
    """)
    Optional<AccountBalanceEntity> findByAccountIdForUpdate(
            @Param("accountId") UUID accountId);
}
