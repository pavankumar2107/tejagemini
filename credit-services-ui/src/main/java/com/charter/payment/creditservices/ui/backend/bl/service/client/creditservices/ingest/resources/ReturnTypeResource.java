package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * ReturnTypeResource
 */
public enum ReturnTypeResource {
    ADMIN("Permanent failure to collect, doesn't try to re-collect"),
    NSF("Insufficient funds, tries to re-collect");

    final String value;
    ReturnTypeResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ReturnTypeResource fromValue(String text) {
        return Arrays.stream(values()).filter(r -> r.value.equals(text)).findFirst().orElse(null);
    }

    @Override
    @JsonValue
    public String toString() {
        return value;
    }
}
