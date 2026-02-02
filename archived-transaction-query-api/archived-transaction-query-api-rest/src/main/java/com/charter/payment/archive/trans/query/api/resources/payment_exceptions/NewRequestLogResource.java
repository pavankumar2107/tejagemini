package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Represents a log to be added to a refund.
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ToString
public class NewRequestLogResource extends RequestLogResource {
  private String refundRequestId;
}
