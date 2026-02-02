package com.charter.payment.creditservices.ui.backend.api.model.constants;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

/**
 * NewChargebackRecordCCTypeModel
 */
public enum NewChargebackRecordCCType {
    VI("VI", CCType.VISA),
    MC("MC", CCType.MC),
    DI("DI", CCType.DISCOVER),
    AMEX("AMEX", CCType.AMEX);

    private final String value;

    @Getter
    private final CCType cpsCardType;

    NewChargebackRecordCCType(String value, CCType cpsCardType) {
        this.value = value;
        this.cpsCardType = cpsCardType;
    }

    @Override
    @JsonValue
    public String toString() {
        return name();
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static NewChargebackRecordCCType fromValue(String value) {
        return Arrays.stream(values()).filter(v -> v.value.equals(value)).findFirst().orElse(null);
    }
}
