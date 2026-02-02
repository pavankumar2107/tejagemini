package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * FileUploadStatusResource
 */
public enum FileUploadStatusResource {
    SUCCESS("SUCCESS"),
    FAIL("FAIL"),
    PROCESSING("PROCESSING"),
    PARTIAL_SUCCESS("PARTIAL_SUCCESS");
    private final String value;

    FileUploadStatusResource(String value) {
        this.value = value;
    }

    @JsonValue
    public String toString() {
        return value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static FileUploadStatusResource fromValue(String text) {
        for (FileUploadStatusResource b : values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
