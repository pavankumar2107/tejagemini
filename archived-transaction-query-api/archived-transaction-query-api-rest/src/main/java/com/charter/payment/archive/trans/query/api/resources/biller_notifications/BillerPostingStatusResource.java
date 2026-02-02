package com.charter.payment.archive.trans.query.api.resources.biller_notifications;

import com.charter.payment.domain.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Indicates whether the payment has been sucessfully reflected within the
 * biller
 */
public enum BillerPostingStatusResource {

    PENDING("PENDING"),
    WAITING("WAITING"),
    PARTIALLY_NOTIFIED("PARTIALLY_NOTIFIED"),
    NOTIFIED("NOTIFIED"),
    FAILED("FAILED");

    private String value;

    BillerPostingStatusResource(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static BillerPostingStatusResource fromValue(String value) {
        for (BillerPostingStatusResource b : BillerPostingStatusResource.values()) {
            if (b.value.equals(value)) {
                return b;
            }
        }
        throw new IllegalArgumentException("Unexpected BillerPostingStatus: '" + value + "'");
    }
}
