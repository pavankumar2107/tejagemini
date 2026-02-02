package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * ReturnSourceResource
 */
public enum ReturnSourceResource {
    PARSER("Signifies this return came from the parser"),
    FORTE_FAILURE("Signifies this return came from Forte failures"),
    FORTE_SUCCESS("Signifies this return came from Forte successes"),
    EXCEPTION_APPROVAL("Signifies this return exception record was approved");

    final String value;
    ReturnSourceResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ReturnSourceResource fromValue(String text) {
        return Arrays.stream(values()).filter(r -> r.value.equals(text)).findFirst().orElse(null);
    }

    @Override
    @JsonValue
    public String toString() {
        return value;
    }
}
