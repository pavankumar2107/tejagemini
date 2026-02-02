package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;


import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Represents a failure to issue a refund.
 */

@Data
public class RefundFailureResource {
  private RefundFailureSourceResource failureSource;
  private Instant timestamp;
  private String reasonCode;
  private String reasonMessage;
  private String sequenceNumber;
  private String fileId;
  private LocalDate failureDate;

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}
