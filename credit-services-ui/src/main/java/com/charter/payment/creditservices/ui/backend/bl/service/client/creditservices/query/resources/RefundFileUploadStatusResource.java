package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RefundFileUploadStatusResource {
    SUCCESS("SUCCESS"),
    PARTIAL_SUCCESS("PARTIAL_SUCCESS"),
    FAIL("FAIL"),
    PROCESSING("PROCESSING");
    private final String value;
    RefundFileUploadStatusResource(String value) {
        this.value = value;
    }

    @JsonValue
    public String toString() {
        return value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static RefundFileUploadStatusResource fromValue(String text) {
        for (RefundFileUploadStatusResource b : values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
