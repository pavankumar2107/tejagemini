package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

/**
 * Used to update the notes on an existing refund request.
 */

@Data
@ToString
public class NotesUpdateResource {
  private String refundRequestId;
  private String notes;
  private Long updatedAt;
}
