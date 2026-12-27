package com.visaflow.acquirer.controller;

import com.visaflow.acquirer.service.AcquirerService;
import com.visaflow.contracts.AuthorizationRequest;
import com.visaflow.contracts.AuthorizationResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/authorizations")
public class AuthorizationController {
    private final AcquirerService acquirerService;

    public AuthorizationController(AcquirerService acquirerService) {
        this.acquirerService = acquirerService;
    }

    @PostMapping
    public AuthorizationResponse authorize(@Valid @RequestBody AuthorizationRequest request) {
        return acquirerService.authorize(request);
    }
}
