package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RefundAttemptStatusResource {
    PENDING("PENDING"),
    SUBMITTED("SUBMITTED"),
    COMPLETE("COMPLETE"),
    UNDELIVERABLE("UNDELIVERABLE"),
    COMPLETE_ERROR("COMPLETE_ERROR");

    private String value;

    RefundAttemptStatusResource(String value) {
        this.value = value;
    }

    @Override
    @JsonValue
    public String toString() {
        return String.valueOf(value);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static RefundAttemptStatusResource fromValue(String text) {
        for (RefundAttemptStatusResource b : RefundAttemptStatusResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
