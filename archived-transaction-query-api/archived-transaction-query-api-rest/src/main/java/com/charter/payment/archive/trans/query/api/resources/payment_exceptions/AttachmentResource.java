package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

import java.math.BigInteger;
import java.time.Instant;

/**
 * Represents a new attachment uploaded by a user.
 */

@Data
@ToString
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
}