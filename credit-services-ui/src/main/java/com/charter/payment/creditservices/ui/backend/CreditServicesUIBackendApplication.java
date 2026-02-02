package com.charter.payment.creditservices.ui.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;


@SpringBootApplication
@EnableCaching
@EnableAsync(proxyTargetClass = true)
public class CreditServicesUIBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(CreditServicesUIBackendApplication.class, args);
    }
}
