package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

import java.time.OffsetDateTime;

/**
 * Represents an attempt to complete/process a refund.
 */

@Data
@ToString
public class RefundAttemptResource {
  private OffsetDateTime submittedTimestamp;
  private RefundMethodResource refundMethod;
  private UserResource initiatedBy;
  private String refundTransactionId;
  private String preAuthTransactionId;
  private String refundRequestId;
  private RefundAttemptStatusResource status;
  private String failureReasonMessage;
  private String failureReasonCode;
  private RefundFailureSourceResource failureSource = null;
  private RefundFailureResource refundFailure;
  private OffsetDateTime completedTimestamp;
}
