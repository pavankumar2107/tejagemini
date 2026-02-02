package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;


import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.time.Instant;

/**
 * Represents an attempt to complete/process a refund.
 */

@Data
public class RefundAttemptResource {
  private Instant submittedTimestamp;
  private RefundMethodResource refundMethod;
  private UserResource initiatedBy;
  private String refundTransactionId;
  private String preAuthTransactionId;
  private String refundRequestId;
  private RefundAttemptStatusResource status;
  private String failureReason;
  private Instant completedTimestamp;

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}
