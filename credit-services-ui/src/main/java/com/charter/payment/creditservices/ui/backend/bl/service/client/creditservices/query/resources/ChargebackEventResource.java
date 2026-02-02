package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * ChargebackEventResource
 */
@Data
public class ChargebackEventResource {
    private String transactionId;
    private ChargebackEventTypeResource eventType;
    private String chargebackFileId;
    private Instant timestamp;
    private BigDecimal amount;

    private UserResource updatedBy;
}