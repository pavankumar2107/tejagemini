package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * Used to submit an existing refund request.
 */

@Data
public class RefundSubmissionResource {
  private RefundMethodResource refundMethod = null;
  private UserResource submittingUser = null;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
