package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

import java.time.Instant;

/**
 * Represents a log that can be added to refunds for a complete history.
 */

@Data
@ToString
public class RequestLogResource {
  private String requestLogId;
  private Instant timestamp;
  private UserResource user;
  private RequestLogTypeResource type;
  private String note;
}