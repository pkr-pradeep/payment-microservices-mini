package com.visaflow.network;

import com.visaflow.contracts.GlobalExceptionHandler;
import com.visaflow.network.config.RoutingProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@EnableConfigurationProperties(RoutingProperties.class)
@Import(GlobalExceptionHandler.class)
public class VisaNetworkApplication {
    public static void main(String[] args) {
        SpringApplication.run(VisaNetworkApplication.class, args);
    }
}
