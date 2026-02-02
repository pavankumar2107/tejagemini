package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Represents an attachment being uploaded by a user.
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ToString
public class AttachmentNewResource extends AttachmentResource {

  private String refundRequestId;
}
