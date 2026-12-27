package com.visaflow.network.controller;

import com.visaflow.contracts.AuthorizationRequest;
import com.visaflow.contracts.AuthorizationResponse;
import com.visaflow.network.service.VisaRoutingService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class VisaNetworkController {
    private final VisaRoutingService routingService;

    public VisaNetworkController(VisaRoutingService routingService) {
        this.routingService = routingService;
    }

    @PostMapping("/authorizations")
    public AuthorizationResponse authorize(@Valid @RequestBody AuthorizationRequest request) {
        return routingService.authorize(request);
    }

    @GetMapping("/transactions/{transactionId}")
    public AuthorizationResponse getTransaction(@PathVariable("transactionId") UUID transactionId) {
        return routingService.get(transactionId);
    }
}
