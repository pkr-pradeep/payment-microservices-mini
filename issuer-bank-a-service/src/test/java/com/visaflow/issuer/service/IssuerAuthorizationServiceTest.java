package com.visaflow.issuer.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.visaflow.contracts.AuthorizationRequest;
import com.visaflow.contracts.AuthorizationResponse;
import com.visaflow.contracts.PaymentStatus;
import com.visaflow.issuer.entity.AccountBalanceEntity;
import com.visaflow.issuer.entity.BankAccountEntity;
import com.visaflow.issuer.repository.AccountBalanceRepository;
import com.visaflow.issuer.repository.BankAccountRepository;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IssuerAuthorizationServiceTest {
    private final BankAccountRepository accounts = mock(BankAccountRepository.class);
    private final AccountBalanceRepository balances = mock(AccountBalanceRepository.class);
    private final IssuerAuthorizationService service =
            new IssuerAuthorizationService(accounts, balances, new BigDecimal("10000.00"));

    @Test
    void approvesWithinBalanceAndDeductsAmount() {
        UUID accountId = UUID.randomUUID();
        BankAccountEntity account = mock(BankAccountEntity.class);
        when(account.getId()).thenReturn(accountId);
        when(account.isActive()).thenReturn(true);
        AccountBalanceEntity balance = new AccountBalanceEntity(account, new BigDecimal("75.00"));
        when(accounts.findByPaymentToken("SIM-A-customer-1")).thenReturn(Optional.of(account));
        when(balances.findByAccount_Id(accountId)).thenReturn(Optional.of(balance));

        AuthorizationResponse response = service.authorize(new AuthorizationRequest(
                UUID.randomUUID(), "SIM-A-customer-1", new BigDecimal("25.00")));

        assertEquals(PaymentStatus.APPROVED, response.status());
        assertEquals(new BigDecimal("50.00"), balance.getBalance());
        verify(balances).save(balance);
    }

    @Test
    void declinesInsufficientBalanceWithoutChangingIt() {
        UUID accountId = UUID.randomUUID();
        BankAccountEntity account = mock(BankAccountEntity.class);
        when(account.getId()).thenReturn(accountId);
        when(account.isActive()).thenReturn(true);
        AccountBalanceEntity balance = new AccountBalanceEntity(account, new BigDecimal("10.00"));
        when(accounts.findByPaymentToken("SIM-A-customer-2")).thenReturn(Optional.of(account));
        when(balances.findByAccount_Id(accountId)).thenReturn(Optional.of(balance));

        AuthorizationResponse response = service.authorize(new AuthorizationRequest(
                UUID.randomUUID(), "SIM-A-customer-2", new BigDecimal("10.01")));

        assertEquals(PaymentStatus.DECLINED, response.status());
        assertEquals("INSUFFICIENT_FUNDS", response.errorCode());
        assertEquals(new BigDecimal("10.00"), balance.getBalance());
        verify(balances, never()).save(balance);
    }
}
