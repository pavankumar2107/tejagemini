package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundAttemptStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundFailureSource;
import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundMethod;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * Refund
 */
@Data
public class RefundAttemptModel {
    private OffsetDateTime submittedTimestamp;
    private RefundMethod refundMethod;
    private BasicUserModel initiatedBy;
    private String refundTransactionId;
    private String preAuthTransactionId;
    private String refundRequestId;
    private RefundAttemptStatus status;
    private String failureReasonMessage;
    private String failureReasonCode;
    private RefundFailureSource failureSource = null;
    private RefundFailureModel refundFailure;
    private OffsetDateTime completedTimestamp;

    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
