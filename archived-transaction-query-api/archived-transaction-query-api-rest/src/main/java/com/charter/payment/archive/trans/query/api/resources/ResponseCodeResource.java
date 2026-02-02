package com.charter.payment.archive.trans.query.api.resources;

import com.charter.payment.domain.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;
public enum ResponseCodeResource {

    SUCCESS("SUCCESS"),
    EFT_ACCOUNT_ERR("EFT_ACCOUNT_ERR"),
    CC_DECLINE("CC_DECLINE"),
    CC_FRAUD("CC_FRAUD"),
    CC_ACCOUNT_ERR("CC_ACCOUNT_ERR"),
    TECHNICAL_ERR("TECHNICAL_ERR"),
    CC_DATA_MISMATCH("CC_DATA_MISMATCH"),
    FAILED_OTHER("FAILED_OTHER");

    private String value;

    ResponseCodeResource(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ResponseCodeResource fromValue(String value) {
        return ResponseCodeResource.fromValue(value, false);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ResponseCodeResource fromValue(String value, boolean allowNull) {
        if (allowNull && value == null) {
            return null;
        }

        for (ResponseCodeResource b : ResponseCodeResource.values()) {
            if (b.value.equals(value)) {
                return b;
            }
        }
        throw new IllegalArgumentException("Unexpected ResponseCodeResource: '" + value + "'");
    }
}
