package com.charter.payment.archive.persist.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

@Data
//@Validated
@ConfigurationProperties(prefix = "atp-persistence")
public class ATPProperties {

    private Datasource datasource;

    //private Batch batch = new Batch();

    /**
     * NOTE: inClauseMaxSize & maxInClauses are used in conjunction such that queries
     * will contain a maximum of maxInClauses "IN" clauses of size inClauseMaxSize,
     * therefore limiting the total retrieved entities per query to (maxInClauses * inClauseMaxSize)
     */

    @Min(1)
    private int inClauseMaxSize = 1000;
    @Min(1)
    private int maxInClauses = 5;

    @Data
    static class Datasource {
        private String url;
        private String platform;
        private String username;
        private String password;
        private int maximumPoolSize;
        private Map<String, String> properties = new HashMap<>();
    }
}
