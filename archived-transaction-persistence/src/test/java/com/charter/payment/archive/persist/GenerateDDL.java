package com.charter.payment.archive.persist;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/**
 * This class is used to generate the DDL file that creates
 * the Payment Data Model's corresponding Oracle database objects.
 */
@SpringBootApplication
@EntityScan("com.charter.payment.archive.persist.domain")
public class GenerateDDL implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(GenerateDDL.class, args);
    }

    public void run(String... args) throws Exception {
        System.out.println("Create the DDL file...");
    }

}
