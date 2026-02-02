package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents an attachment being uploaded by a user.
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class AttachmentNewResource extends AttachmentResource {
  private String refundRequestId;
  private String associatedEntityId;

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}
