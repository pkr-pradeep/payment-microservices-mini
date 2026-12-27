package com.visaflow.issuer.repository;

import com.visaflow.issuer.entity.BankAccountEntity;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccountEntity, UUID> {
    Optional<BankAccountEntity> findByPaymentToken(String paymentToken);
    boolean existsByPaymentToken(String paymentToken);
}
