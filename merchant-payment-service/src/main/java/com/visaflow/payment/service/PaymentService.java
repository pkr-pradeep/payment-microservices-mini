package com.visaflow.payment.service;

import com.visaflow.contracts.AuthorizationRequest;
import com.visaflow.contracts.AuthorizationResponse;
import com.visaflow.contracts.InitiatePaymentRequest;
import com.visaflow.contracts.OrderResponse;
import com.visaflow.contracts.OrderStatusUpdateRequest;
import com.visaflow.contracts.PaymentResponse;
import com.visaflow.contracts.PaymentStatus;
import com.visaflow.payment.entity.PaymentEntity;
import com.visaflow.payment.repository.PaymentRepository;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentService {
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentRepository payments;
    private final RestClient restClient;
    private final String orderServiceUrl;
    private final String acquirerServiceUrl;

    public PaymentService(
            PaymentRepository payments,
            RestClient restClient,
            @Value("${services.order.url}") String orderServiceUrl,
            @Value("${services.acquirer.url}") String acquirerServiceUrl) {
        this.payments = payments;
        this.restClient = restClient;
        this.orderServiceUrl = orderServiceUrl;
        this.acquirerServiceUrl = acquirerServiceUrl;
    }

    public PaymentResponse initiate(UUID orderId, InitiatePaymentRequest request) {
        OrderResponse order = loadOrder(orderId);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Order service returned an empty response");
        }
        if (order.status() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is not awaiting payment");
        }

        PaymentEntity payment = payments.save(
                new PaymentEntity(orderId, UUID.randomUUID(), order.totalAmount()));
        payment.setStatus(PaymentStatus.PROCESSING);
        payments.save(payment);
        try {
            updateOrderStatus(orderId, PaymentStatus.PROCESSING);
        } catch (ResponseStatusException exception) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setErrorCode("ORDER_SERVICE_UNAVAILABLE");
            payments.save(payment);
            throw exception;
        }
        log.info("Initiating payment {} for order {}", payment.getId(), orderId);

        AuthorizationResponse authorization;
        try {
            authorization = restClient.post()
                    .uri(acquirerServiceUrl + "/api/authorizations")
                    .body(new AuthorizationRequest(payment.getTransactionId(),
                            request.paymentToken(), payment.getAmount()))
                    .retrieve().body(AuthorizationResponse.class);
            if (authorization == null) {
                throw new RestClientException("Acquirer service returned an empty response");
            }
        } catch (RestClientException exception) {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setErrorCode("AUTHORIZATION_UNAVAILABLE");
            payments.save(payment);
            updateOrderStatus(orderId, PaymentStatus.FAILED);
            log.error("Authorization failed for payment {}", payment.getId(), exception);
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Authorization service call failed", exception);
        }

        payment.setStatus(authorization.status());
        payment.setErrorCode(authorization.errorCode());
        payments.save(payment);
        updateOrderStatus(orderId, authorization.status());
        log.info("Payment {} completed with status {}", payment.getId(), payment.getStatus());
        return toResponse(payment);
    }

    public PaymentResponse get(UUID paymentId) {
        return payments.findById(paymentId).map(PaymentService::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    }

    public PaymentResponse getByTransactionId(UUID transactionId) {
        return payments.findByTransactionId(transactionId).map(PaymentService::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
    }

    private void updateOrderStatus(UUID orderId, PaymentStatus status) {
        try {
            restClient.put()
                    .uri(orderServiceUrl + "/api/orders/{id}/status", orderId)
                    .body(new OrderStatusUpdateRequest(status))
                    .retrieve().toBodilessEntity();
        } catch (RestClientException exception) {
            log.error("Order status update failed for order {}", orderId, exception);
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Order service status update failed", exception);
        }
    }

    private OrderResponse loadOrder(UUID orderId) {
        try {
            return restClient.get()
                    .uri(orderServiceUrl + "/api/orders/{id}", orderId)
                    .retrieve().body(OrderResponse.class);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found", exception);
            }
            log.error("Order lookup failed for order {}", orderId, exception);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Order service lookup failed", exception);
        } catch (RestClientException exception) {
            log.error("Order lookup failed for order {}", orderId, exception);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Order service lookup failed", exception);
        }
    }

    private static PaymentResponse toResponse(PaymentEntity payment) {
        return new PaymentResponse(payment.getId(), payment.getOrderId(), payment.getTransactionId(),
                payment.getAmount(), payment.getStatus(), payment.getErrorCode(),
                payment.getCreatedAt(), payment.getUpdatedAt());
    }
}
