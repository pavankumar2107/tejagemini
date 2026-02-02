package com.charter.payment.archive.trans.query;

import lombok.Data;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;

@Data
@Validated
@ConfigurationProperties(prefix = "transaction-query-bl")
public class ArchivedTransactionQueryOpsProperties {

    private FalloutAlerting falloutAlerting = new FalloutAlerting();

    @Validated
    public static class FalloutAlerting {
        @Setter
        @NotBlank
        private String transactionQueryFailureImpact;

        public String formTransactionQueryFailureImpact() {
            return transactionQueryFailureImpact;
        }
    }
}
