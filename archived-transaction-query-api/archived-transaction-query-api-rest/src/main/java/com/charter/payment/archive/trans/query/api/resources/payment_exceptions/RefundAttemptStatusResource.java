package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum RefundAttemptStatusResource {
    PENDING("PENDING"),
    SUBMITTED("SUBMITTED"),
    COMPLETE("COMPLETE"),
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
