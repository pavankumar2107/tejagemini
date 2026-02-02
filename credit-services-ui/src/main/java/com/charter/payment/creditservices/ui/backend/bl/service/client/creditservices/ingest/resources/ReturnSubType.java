package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * ReturnSubType
 */
public enum ReturnSubType {
    RETURN("Signifies this return came from the parser"),
    RETURN_FEE("Fee associated with a returned charge (specific by state)"),
    RETURN_AND_FEE("Record contains both return and fee amount");

    final String value;
    ReturnSubType(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ReturnSubType fromValue(String text) {
        return Arrays.stream(values()).filter(r -> r.value.equals(text)).findFirst().orElse(null);
    }

    @Override
    @JsonValue
    public String toString() {
        return value;
    }
}
