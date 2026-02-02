package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a failure to issue a refund.
 */

@Data
@ToString
public class RefundFailureResource {
  private RefundFailureSourceResource failureSource;
  private Instant timestamp;
  private String reasonCode;
  private String reasonMessage;
  private String sequenceNumber;
  private String fileId;
  private LocalDate failureDate;
}
