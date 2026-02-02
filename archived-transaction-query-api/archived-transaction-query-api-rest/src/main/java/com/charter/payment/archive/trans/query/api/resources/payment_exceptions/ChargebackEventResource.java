package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * ChargebackEventResource
 */
@Data
@ToString
public class ChargebackEventResource {
    private String transactionId;
    private ChargebackEventTypeResource eventType;
    private String chargebackFileId;
    private Instant timestamp;
    private BigDecimal amount;
}