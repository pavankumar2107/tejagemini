package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Gets or Sets EFTAccountType
 */
public enum EFTAccountTypeResource {
    CHECKING("CHECKING"),
    SAVINGS("SAVINGS"),
    COMMERCIAL("COMMERCIAL");

    private final String value;

    EFTAccountTypeResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static EFTAccountTypeResource fromValue(String text) {
        for (EFTAccountTypeResource b : EFTAccountTypeResource.values()) {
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
