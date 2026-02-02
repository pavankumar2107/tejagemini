package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * ChargebackCycleResource
 */
public enum ChargebackCycleResource {
    FIRST_TIME(1),
    VISA_SECOND_TIME(2),
    MC_SECOND_TIME(3),
    VISA_RESOLUTION(9);

    private int value;

    ChargebackCycleResource(int value) {
        this.value = value;
    }

    @JsonValue
    public int getValue() {
        return value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ChargebackCycleResource fromValue(int value) {
        return Arrays.stream(values()).filter(r -> r.value == value).findFirst().orElse(null);
    }
}
