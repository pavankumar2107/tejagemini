package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * BatchedEntityTypeResource
 */
public enum BatchedEntityTypeResource {
    REFUND_ATTEMPT("REFUND_ATTEMPT"),
    CHARGEBACK_RECORD("CHARGEBACK_RECORD"),
    RETURN("RETURN");

    final String value;
    BatchedEntityTypeResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static BatchedEntityTypeResource fromValue(String text) {
        return Arrays.stream(values()).filter(r -> r.value.equals(text)).findFirst().orElse(null);
    }

    @Override
    @JsonValue
    public String toString() {
        return value;
    }
}
