package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

/**
 * Used to submit an existing refund request.
 */

@Data
@ToString
public class RefundSubmissionResource {
  private RefundMethodResource refundMethod = null;
  private UserResource submittingUser = null;
}
