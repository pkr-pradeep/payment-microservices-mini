package com.visaflow.network.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.visaflow.contracts.AuthorizationRequest;
import com.visaflow.contracts.AuthorizationResponse;
import com.visaflow.contracts.PaymentStatus;
import com.visaflow.network.config.Issuer;
import com.visaflow.network.config.RoutingProperties;
import com.visaflow.network.entity.TransactionEntity;
import com.visaflow.network.repository.TransactionRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

class VisaRoutingServiceTest {
    private final TransactionRepository transactions = mock(TransactionRepository.class);
    private final RestClient restClient = mock(RestClient.class);
    private final VisaRoutingService service = new VisaRoutingService(
            transactions,
            new RoutingProperties(List.of(
                    new Issuer("BANK_A", List.of("SIM-A-"), "http://issuer-a"),
                    new Issuer("BANK_B", List.of("SIM-B-"), "http://issuer-b"))),
            restClient);

    @Test
    void unknownTokenPrefixFailsWithoutCallingAnyIssuer() {
        when(transactions.save(any(TransactionEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        AuthorizationRequest request = new AuthorizationRequest(
                UUID.randomUUID(), "SIM-UNKNOWN-1", new BigDecimal("8.00"));

        AuthorizationResponse response = service.authorize(request);

        assertEquals(PaymentStatus.FAILED, response.status());
        assertEquals("UNKNOWN_ISSUER_RANGE", response.errorCode());
        verify(restClient, never()).post();
        verify(transactions, org.mockito.Mockito.times(2)).save(any(TransactionEntity.class));
    }
}
