package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Read-Only
 */
public enum EnhancedProcessingTypeResource {
    LEVEL2("LEVEL2"),
    LEVEL3("LEVEL3"),
    DISCOVER("DISCOVER"),
    NONE("NONE");

    private final String value;

    EnhancedProcessingTypeResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static EnhancedProcessingTypeResource fromValue(String text) {
        for (EnhancedProcessingTypeResource b : EnhancedProcessingTypeResource.values()) {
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
