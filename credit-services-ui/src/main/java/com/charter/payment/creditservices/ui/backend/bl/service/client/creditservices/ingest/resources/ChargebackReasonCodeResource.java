package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

/**
 * CharegbackReasonCodeResource
 */
public enum ChargebackReasonCodeResource {
    FRAUD("FRAUD"),
    SERVICE("SERVICE"),
    PAY_DISPUTE("PAY_DISPUTE"),
    CANCELLATION("CANCELLATION"),
    OTHER("OTHER"),
    INQUIRY("INQUIRY");

    private final String value;
    ChargebackReasonCodeResource(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ChargebackReasonCodeResource fromValue(String value) {
        return Arrays.stream(values()).filter(r -> r.value.equals(value)).findFirst().orElse(null);
    }
}
