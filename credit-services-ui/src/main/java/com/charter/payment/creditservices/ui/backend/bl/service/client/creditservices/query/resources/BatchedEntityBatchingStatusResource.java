package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * BatchedEntityBatchingStatusResource
 */
public enum BatchedEntityBatchingStatusResource {
    INDETERMINATE("INDETERMINATE"),
    PERSISTED("PERSISTED"),
    SUBMITTING("SUBMITTING"),
    SUBMITTED("SUBMITTED"),
    SUBMISSION_FAILED("SUBMISSION_FAILED"),
    COMPLETE("COMPLETE"),
    NOT_BATCHED("NOT_BATCHED");

    final String value;
    BatchedEntityBatchingStatusResource(String value) {
        this.value = value;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static BatchedEntityBatchingStatusResource fromValue(String text) {
        return Arrays.stream(values()).filter(r -> r.value.equals(text)).findFirst().orElse(null);
    }

    @Override
    @JsonValue
    public String toString() {
        return value;
    }
}
