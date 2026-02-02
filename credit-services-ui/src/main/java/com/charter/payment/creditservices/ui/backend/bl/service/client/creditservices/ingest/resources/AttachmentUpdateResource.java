package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigInteger;
import java.time.Instant;

/**
 * Represents a new attachment uploaded by a user.
 */

@Data
public class AttachmentUpdateResource {
  private String refundRequestId;
  private String attachmentId;
  @JsonProperty("name")
  private String filename;
  @JsonProperty("comment")
  private String comments;
  private String previousComment;

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}
