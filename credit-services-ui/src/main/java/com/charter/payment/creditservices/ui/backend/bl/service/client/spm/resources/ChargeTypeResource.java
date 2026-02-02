package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Gets or Sets ChargeType
 */
public enum ChargeTypeResource {
    AUTOPAY("AUTOPAY"),
    PPV("PPV"),
    OTP("OTP"),
    DEVICE("DEVICE");

    private final String value;

    ChargeTypeResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ChargeTypeResource fromValue(String text) {
        for (ChargeTypeResource b : ChargeTypeResource.values()) {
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
