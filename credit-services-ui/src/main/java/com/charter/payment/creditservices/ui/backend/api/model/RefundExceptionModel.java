package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundExceptionCode;
import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundExceptionSource;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;

/**
 * RefundException
 */
@Data
public class RefundExceptionModel {
    private Instant refundAttemptSubmissionTimestamp;

    @JsonProperty("refundExceptionId")
    private String refundExceptionId;

    @JsonProperty("refundExceptionCode")
    private RefundExceptionCode refundExceptionCode;

    @JsonProperty("refundExceptionMessage")
    private String refundExceptionMessage;

    @JsonProperty("refundExceptionTimestamp")
    private Instant refundExceptionTimestamp;

    @JsonProperty("refundExceptionHandled")
    private Boolean refundExceptionHandled;

    private RefundExceptionSource source;
    private String refundExceptionFileId;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
