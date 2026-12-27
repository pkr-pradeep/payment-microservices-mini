package com.visaflow.acquirer.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class HttpClientConfiguration {
    @Bean
    RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }
}
