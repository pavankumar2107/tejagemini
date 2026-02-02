package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * ReturnStatusResource
 */
public enum ReturnStatusResource {
    COMPLETE("COMPLETE"),
    PROCESSING("PROCESSING"),
    RECOVERED("RECOVERED"),
    NOT_RECOVERED("NOT_RECOVERED");

    String value;

    ReturnStatusResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ReturnStatusResource fromValue(String text) {
        return Arrays.stream(values()).filter(r -> r.value.equals(text)).findFirst().orElse(null);
    }

    @Override
    @JsonValue
    public String toString() {
        return value;
    }
}
