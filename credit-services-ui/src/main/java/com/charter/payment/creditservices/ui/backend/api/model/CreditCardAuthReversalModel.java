package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * CreditCardAuthReversal
 */
@Data
public class CreditCardAuthReversalModel {
    @JsonProperty("authReversalTimestamp")
    private Instant authReversalTimestamp;

    @JsonProperty("authReversalAmount")
    private BigDecimal authReversalAmount;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
