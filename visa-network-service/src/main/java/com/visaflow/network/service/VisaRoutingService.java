package com.visaflow.network.service;

import com.visaflow.contracts.AuthorizationRequest;
import com.visaflow.contracts.AuthorizationResponse;
import com.visaflow.contracts.PaymentStatus;
import com.visaflow.network.config.Issuer;
import com.visaflow.network.config.RoutingProperties;
import com.visaflow.network.entity.TransactionEntity;
import com.visaflow.network.repository.TransactionRepository;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VisaRoutingService {
    private static final Logger log = LoggerFactory.getLogger(VisaRoutingService.class);
    private final TransactionRepository transactions;
    private final RoutingProperties routing;
    private final RestClient restClient;

    public VisaRoutingService(
            TransactionRepository transactions, RoutingProperties routing, RestClient restClient) {
        this.transactions = transactions;
        this.routing = routing;
        this.restClient = restClient;
    }

    public AuthorizationResponse authorize(AuthorizationRequest request) {
        TransactionEntity transaction = transactions.save(
                new TransactionEntity(request.transactionId(), request.amount()));
        Issuer issuer = findIssuer(request.paymentToken());
        if (issuer == null) {
            return complete(transaction, PaymentStatus.FAILED, "UNKNOWN_ISSUER_RANGE",
                    "No issuer is configured for this simulated payment token");
        }

        transaction.setIssuerCode(issuer.code());
        transactions.save(transaction);
        log.info("Routing transaction {} to issuer {}", request.transactionId(), issuer.code());
        try {
            AuthorizationResponse response = restClient.post()
                    .uri(issuer.serviceUrl() + "/api/authorizations")
                    .body(request)
                    .retrieve().body(AuthorizationResponse.class);
            if (response == null) {
                throw new RestClientException("Issuer returned an empty response");
            }
            return complete(transaction, response.status(), response.errorCode(), response.message());
        } catch (RestClientException exception) {
            log.error("Issuer {} call failed for transaction {}", issuer.code(), request.transactionId(), exception);
            return complete(transaction, PaymentStatus.FAILED, "ISSUER_UNAVAILABLE",
                    "The selected issuer could not process the authorization");
        }
    }

    public AuthorizationResponse get(UUID transactionId) {
        TransactionEntity transaction = transactions.findById(transactionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        return new AuthorizationResponse(transaction.getId(), transaction.getStatus(),
                transaction.getErrorCode(), null, transaction.getCompletedAt() == null
                        ? transaction.getCreatedAt() : transaction.getCompletedAt());
    }

    private Issuer findIssuer(String token) {
        return routing.issuers().stream()
                .filter(issuer -> issuer.prefixes().stream().anyMatch(token::startsWith))
                .findFirst().orElse(null);
    }

    private AuthorizationResponse complete(
            TransactionEntity transaction, PaymentStatus status, String errorCode, String message) {
        transaction.setStatus(status);
        transaction.setErrorCode(errorCode);
        transactions.save(transaction);
        return new AuthorizationResponse(transaction.getId(), status, errorCode, message, Instant.now());
    }
}
