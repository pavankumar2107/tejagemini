package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Gets or Sets RefundReason
 */
public enum RefundReasonResource {
    DUPLICATE_PAYMENT("DUPLICATE_PAYMENT"),
    OVERPAYMENT("OVERPAYMENT"),
    SLA("SLA"),
    DISCRETIONARY("DISCRETIONARY"),

    CANCELED("CANCELED"),
    PAID_IN_ERROR("PAID_IN_ERROR"),
    OTHER("OTHER"),

    XSTORE_PAYMENT_REVERSAL("XSTORE_PAYMENT_REVERSAL");

    private String value;

    RefundReasonResource(String value) {
        this.value = value;
    }

    @Override
    @JsonValue
    public String toString() {
        return String.valueOf(value);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static RefundReasonResource fromValue(String text) {
        for (RefundReasonResource b : RefundReasonResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }
}
