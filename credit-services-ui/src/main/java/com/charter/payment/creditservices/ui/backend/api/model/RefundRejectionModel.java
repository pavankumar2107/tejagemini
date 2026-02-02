package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundRejectionCode;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;

/**
 * RefundRejection
 */
@Data
public class RefundRejectionModel {
    @JsonProperty("refundRejectionId")
    private String refundRejectionId;

    @JsonProperty("refundRejectionCode")
    private RefundRejectionCode refundRejectionCode;

    @JsonProperty("refundRejectionMessage")
    private String refundRejectionMessage;

    @JsonProperty("refundRejectionTimestamp")
    private Instant refundRejectionTimestamp;

    @JsonProperty("refundRejectionHandled")
    private Boolean refundRejectionHandled;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
