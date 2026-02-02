package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * ChargebackEventTypeResource
 */
public enum ChargebackEventTypeResource {
    RECEIVED("RECEIVED"),
    ACCEPTED("ACCEPTED"),
    CHALLENGED("CHALLENGED"),
    CHALLENGED_LOST("CHALLENGED_LOST"),
    CHALLENGED_WON("CHALLENGED_WON"),
    COMPLIANCE("COMPLIANCE");

    private String value;

    ChargebackEventTypeResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ChargebackEventTypeResource fromValue(String value) {
        for (ChargebackEventTypeResource b : ChargebackEventTypeResource.values()) {
            if (b.value.equals(value)) {
                return b;
            }
        }
        throw new IllegalArgumentException("Unexpected ChargebackEventTypeResource: '" + value + "'");
    }
}