package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundFailureSource;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Refund
 */
@Data
public class RefundFailureModel {
    private RefundFailureSource failureSource;
    private Instant timestamp;
    private String reasonCode;
    private String reasonMessage;
    private String sequenceNumber;
    private String fileId;
    private LocalDate failureDate;

    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
