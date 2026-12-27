package com.visaflow.issuer.repository;

import com.visaflow.issuer.entity.AccountBalanceEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountBalanceRepository extends JpaRepository<AccountBalanceEntity, UUID> {
    Optional<AccountBalanceEntity> findByAccount_Id(UUID accountId);
}
