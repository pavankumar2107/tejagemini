package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Gets or Sets CardType
 */
public enum CardTypeResource {
    VISA("VISA"),
    MC("MC"),
    DISCOVER("DISCOVER"),
    AMEX("AMEX");

    private final String value;

    CardTypeResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static CardTypeResource fromValue(String text) {
        for (CardTypeResource b : CardTypeResource.values()) {
            if (String.valueOf(b.value).equals(text)) {
                return b;
            }
        }
        return null;
    }

    @Override
    @JsonValue
    public String toString() {
        return value;
    }
}
