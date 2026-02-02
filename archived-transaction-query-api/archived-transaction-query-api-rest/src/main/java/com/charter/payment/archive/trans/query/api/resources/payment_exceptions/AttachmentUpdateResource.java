package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

/**
 * Represents a new attachment uploaded by a user.
 */

@Data
@ToString
public class AttachmentUpdateResource {
  private String refundRequestId;
  private String attachmentId;
  private String name;
  private String comment;
  private String previousComment;
}