package com.visaflow.issuer;

import com.visaflow.contracts.GlobalExceptionHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(GlobalExceptionHandler.class)
public class IssuerBankBApplication {
    public static void main(String[] args) {
        SpringApplication.run(IssuerBankBApplication.class, args);
    }
}
