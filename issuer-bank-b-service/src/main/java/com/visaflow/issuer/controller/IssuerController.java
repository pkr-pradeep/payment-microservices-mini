package com.visaflow.issuer.controller;

import com.visaflow.contracts.AuthorizationRequest;
import com.visaflow.contracts.AuthorizationResponse;
import com.visaflow.contracts.BankAccountResponse;
import com.visaflow.contracts.CreateBankAccountRequest;
import com.visaflow.issuer.service.IssuerAuthorizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class IssuerController {
    private final IssuerAuthorizationService issuerService;

    public IssuerController(IssuerAuthorizationService issuerService) {
        this.issuerService = issuerService;
    }

    @PostMapping("/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public BankAccountResponse createAccount(@Valid @RequestBody CreateBankAccountRequest request) {
        return issuerService.createAccount(request);
    }

    @PostMapping("/authorizations")
    public AuthorizationResponse authorize(@Valid @RequestBody AuthorizationRequest request) {
        return issuerService.authorize(request);
    }
}
