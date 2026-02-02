package com.charter.payment.archive.trans.query.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.charter.payment.archive", "com.charter.payment.client"})
public class ArchivedTransactionQueryAPIApplication {
    public static void main(String[] args) {
        SpringApplication.run(ArchivedTransactionQueryAPIApplication.class, args);
    }
}
