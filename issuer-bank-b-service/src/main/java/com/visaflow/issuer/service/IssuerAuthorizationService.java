package com.visaflow.issuer.service;

import com.visaflow.contracts.AuthorizationRequest;
import com.visaflow.contracts.AuthorizationResponse;
import com.visaflow.contracts.BankAccountResponse;
import com.visaflow.contracts.CreateBankAccountRequest;
import com.visaflow.contracts.PaymentStatus;
import com.visaflow.issuer.entity.AccountBalanceEntity;
import com.visaflow.issuer.entity.BankAccountEntity;
import com.visaflow.issuer.repository.AccountBalanceRepository;
import com.visaflow.issuer.repository.BankAccountRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class IssuerAuthorizationService {
    private static final Logger log = LoggerFactory.getLogger(IssuerAuthorizationService.class);
    private final BankAccountRepository accounts;
    private final AccountBalanceRepository balances;
    private final BigDecimal maximumAuthorizationAmount;

    public IssuerAuthorizationService(
            BankAccountRepository accounts,
            AccountBalanceRepository balances,
            @Value("${issuer.maximum-authorization-amount}") BigDecimal maximumAuthorizationAmount) {
        this.accounts = accounts;
        this.balances = balances;
        this.maximumAuthorizationAmount = maximumAuthorizationAmount;
    }

    @Transactional
    public BankAccountResponse createAccount(CreateBankAccountRequest request) {
        if (accounts.existsByPaymentToken(request.paymentToken())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment token is already registered");
        }
        BankAccountEntity account = accounts.save(new BankAccountEntity(request.paymentToken()));
        AccountBalanceEntity balance = balances.save(
                new AccountBalanceEntity(account, request.openingBalance()));
        log.info("Created issuer account {}", account.getId());
        return new BankAccountResponse(account.getId(), balance.getBalance(), account.isActive());
    }

    @Transactional
    public AuthorizationResponse authorize(AuthorizationRequest request) {
        BankAccountEntity account = accounts.findByPaymentToken(request.paymentToken()).orElse(null);
        if (account == null) {
            return response(request, PaymentStatus.DECLINED, "ACCOUNT_NOT_FOUND", "No account matches this token");
        }
        if (!account.isActive()) {
            return response(request, PaymentStatus.DECLINED, "ACCOUNT_BLOCKED", "Account is not active");
        }
        if (request.amount().compareTo(maximumAuthorizationAmount) > 0) {
            return response(request, PaymentStatus.DECLINED, "AUTHORIZATION_LIMIT_EXCEEDED",
                    "Authorization exceeds this issuer's configured limit");
        }
        AccountBalanceEntity balance = balances.findByAccountIdForUpdate(account.getId())
                .orElseThrow(() -> new IllegalStateException("Account balance is missing"));
        if (balance.getBalance().compareTo(request.amount()) < 0) {
            return response(request, PaymentStatus.DECLINED, "INSUFFICIENT_FUNDS", "Insufficient available balance");
        }
        balance.setBalance(balance.getBalance().subtract(request.amount()));
        balances.save(balance);
        log.info("Approved transaction {} for issuer account {}", request.transactionId(), account.getId());
        return response(request, PaymentStatus.APPROVED, null, "Authorization approved");
    }

    private static AuthorizationResponse response(
            AuthorizationRequest request, PaymentStatus status, String errorCode, String message) {
        return new AuthorizationResponse(request.transactionId(), status, errorCode, message, Instant.now());
    }
}
