package com.visaflow.network.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "visa.routing")
public record RoutingProperties(List<Issuer> issuers) {
    public RoutingProperties {
        issuers = List.copyOf(issuers);
    }
}
