package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;

/**
 * ChargebackEventResource
 */
@Data
public class ChargebackEventResource {
    @JsonProperty("eventType")
    private ChargebackEventTypeResource eventType;

    @JsonProperty("timestamp")
    private Instant timestamp;
}