package com.charter.payment.archive.persist;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import jakarta.validation.constraints.Min;
import java.util.HashMap;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "test-persistence")
public class TestProperties {

    private Datasource datasource;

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
        private int maximumPoolSize = 10;
        private Map<String, String> properties = new HashMap<>();
    }
}
