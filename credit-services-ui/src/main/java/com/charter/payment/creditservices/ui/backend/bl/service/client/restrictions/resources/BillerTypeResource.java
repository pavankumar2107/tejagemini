package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum BillerTypeResource {
    CSG("CSG"),
    AMDOCS("AMDOCS"),
    ICOMS("ICOMS");

    private String value;

    BillerTypeResource(String value) {
        this.value = value;
    }

    @Override
    @JsonValue
    public String toString() {
        return String.valueOf(value);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static BillerTypeResource fromValue(String text) {
        for (BillerTypeResource r : BillerTypeResource.values()) {
            if (String.valueOf(r.value).equals(text)) {
                return r;
            }
        }
        return null;
    }
}
