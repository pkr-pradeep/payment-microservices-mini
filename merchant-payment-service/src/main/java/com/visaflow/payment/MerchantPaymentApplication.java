package com.visaflow.payment;

import com.visaflow.contracts.GlobalExceptionHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(GlobalExceptionHandler.class)
public class MerchantPaymentApplication {
    public static void main(String[] args) {
        SpringApplication.run(MerchantPaymentApplication.class, args);
    }
}
