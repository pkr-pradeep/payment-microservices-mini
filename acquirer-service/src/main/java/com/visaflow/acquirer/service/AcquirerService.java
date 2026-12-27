package com.visaflow.acquirer.service;

import com.visaflow.contracts.AuthorizationRequest;
import com.visaflow.contracts.AuthorizationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AcquirerService {
    private static final Logger log = LoggerFactory.getLogger(AcquirerService.class);
    private final RestClient restClient;
    private final String visaNetworkUrl;

    public AcquirerService(
            RestClient restClient, @Value("${services.visa-network.url}") String visaNetworkUrl) {
        this.restClient = restClient;
        this.visaNetworkUrl = visaNetworkUrl;
    }

    public AuthorizationResponse authorize(AuthorizationRequest request) {
        log.info("Forwarding authorization transaction {} to VISA Network", request.transactionId());
        try {
            AuthorizationResponse response = restClient.post()
                    .uri(visaNetworkUrl + "/api/authorizations")
                    .body(request)
                    .retrieve().body(AuthorizationResponse.class);
            if (response == null) {
                throw new RestClientException("VISA Network returned an empty response");
            }
            return response;
        } catch (RestClientException exception) {
            log.error("VISA Network call failed for transaction {}", request.transactionId(), exception);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "VISA Network is unavailable", exception);
        }
    }
}
