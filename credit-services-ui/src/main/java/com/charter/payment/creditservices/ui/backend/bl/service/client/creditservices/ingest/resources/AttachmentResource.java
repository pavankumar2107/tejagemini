package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.UserResource;
import lombok.Data;

import java.math.BigInteger;
import java.time.*;
/**
 * Represents a new attachment uploaded by a user.
 */

@Data
public class AttachmentResource {
  private String refundRequestId;
  private String attachmentId;
  private Instant createdAt;
  private UserResource uploadedBy;
  private String name;
  private String comment;
  private BigInteger fileSize;
  private AttachmentMimeTypeResource mimeType;
  private String data;

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}