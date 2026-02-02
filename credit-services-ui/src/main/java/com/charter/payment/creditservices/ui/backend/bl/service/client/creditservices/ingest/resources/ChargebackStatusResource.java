package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * ChargebackStatusResource
 */
public enum ChargebackStatusResource {
    RECEIVED("RECEIVED"),
    ACCEPTED("ACCEPTED"),
    AUTO_ACCEPTED("AUTO_ACCEPTED"),
    CHALLENGED("CHALLENGED"),
    CHALLENGED_LOST("CHALLENGED_LOST"),
    CHALLENGED_WON("CHALLENGED_WON"),
    COMPLIANCE("COMPLIANCE"),
    DECISIONED_BY_BANK("DECISIONED_BY_BANK");

    String value;

    ChargebackStatusResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ChargebackStatusResource fromValue(String text) {
        return Arrays.stream(values()).filter(r -> r.value.equals(text)).findFirst().orElse(null);
    }

    @Override
    @JsonValue
    public String toString() {
        return value;
    }
}
