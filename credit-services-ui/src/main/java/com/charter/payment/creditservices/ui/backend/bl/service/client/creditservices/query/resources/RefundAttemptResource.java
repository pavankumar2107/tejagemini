package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;


import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * Represents an attempt to complete/process a refund.
 */

@Data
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

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}
