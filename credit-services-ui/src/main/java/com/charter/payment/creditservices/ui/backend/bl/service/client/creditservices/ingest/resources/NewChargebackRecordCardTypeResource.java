package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Arrays;

/**
 * NewChargebackRecordCardTypeResource
 */
public enum NewChargebackRecordCardTypeResource {
    VI("VI", CardTypeResource.VISA),
    MC("MC", CardTypeResource.MC),
    DI("DI", CardTypeResource.DISCOVER),
    AMEX("AMEX", CardTypeResource.AMEX);

    @Getter
    private final String value;

    @Getter
    private final CardTypeResource cpsCardType;

    NewChargebackRecordCardTypeResource(String value, CardTypeResource cpsCardType) {
        this.value = value;
        this.cpsCardType = cpsCardType;
    }

    @Override
    @JsonValue
    public String toString() {
        return name();
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static NewChargebackRecordCardTypeResource fromValue(String value) {
        return Arrays.stream(values()).filter(v -> v.value.equals(value)).findFirst().orElse(null);
    }

    public static NewChargebackRecordCardTypeResource fromCardTypeResource(CardTypeResource value) {
        return Arrays.stream(values()).filter(v -> v.cpsCardType.equals(value)).findFirst().orElse(null);
    }
}
