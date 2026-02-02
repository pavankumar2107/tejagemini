package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentExceptionsStatusResource {
    PENDING("PENDING"),
    PENDING_APPROVAL("PENDING_APPROVAL"),
    SUBMITTED("SUBMITTED"),
    APPROVED("APPROVED"),
    REJECTED("REJECTED"),
    COMPLETE("COMPLETE"),
    COMPLETED_EXTERNALLY("COMPLETED_EXTERNALLY"),
    CANCELLED("CANCELLED"),
    EXCEPTION("EXCEPTION");

    private String value;

    PaymentExceptionsStatusResource(String value) {
        this.value = value;
    }

    @Override
    @JsonValue
    public String toString() {
        return String.valueOf(value);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static PaymentExceptionsStatusResource fromValue(String text) {
        for (PaymentExceptionsStatusResource b : PaymentExceptionsStatusResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}