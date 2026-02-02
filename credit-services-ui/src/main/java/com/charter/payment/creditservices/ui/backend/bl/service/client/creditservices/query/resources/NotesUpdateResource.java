package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * Used to update the notes on an existing refund request.
 */

@Data
public class NotesUpdateResource {
  private String refundRequestId;
  private String notes;
  private Long updatedAt;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
