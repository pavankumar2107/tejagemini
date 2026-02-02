package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * Represents a new attachment uploaded by a user.
 */

@Data
public class AttachmentUpdateResource {
  private String refundRequestId;
  private String attachmentId;
  private String name;
  private String comment;
  private String previousComment;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}