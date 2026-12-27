package com.visaflow.payment.controller;

import com.visaflow.contracts.InitiatePaymentRequest;
import com.visaflow.contracts.PaymentResponse;
import com.visaflow.payment.service.PaymentService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders/{orderId}/payments")
    public ResponseEntity<PaymentResponse> initiate(
            @PathVariable("orderId") UUID orderId, @Valid @RequestBody InitiatePaymentRequest request) {
        PaymentResponse payment = paymentService.initiate(orderId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/payments/{id}").buildAndExpand(payment.paymentId()).toUri();
        return ResponseEntity.created(location).body(payment);
    }

    @GetMapping("/payments/{paymentId}")
    public PaymentResponse getPayment(@PathVariable("paymentId") UUID paymentId) {
        return paymentService.get(paymentId);
    }

    @GetMapping("/transactions/{transactionId}")
    public PaymentResponse getTransaction(@PathVariable("transactionId") UUID transactionId) {
        return paymentService.getByTransactionId(transactionId);
    }
}
