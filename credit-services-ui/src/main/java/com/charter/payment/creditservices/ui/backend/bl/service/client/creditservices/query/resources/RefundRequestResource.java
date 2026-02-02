package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;
import java.util.List;

/**
 * RefundRequest
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RefundRequestResource extends PaymentExceptionResource {
  @JsonProperty("refundRequestId")
  private String refundRequestId = null;

  @JsonProperty("refundReasonCode")
  private String reasonCode = null;

  @JsonProperty("refundRequestType")
  private String refundRequestType = null;

  @JsonProperty("refundType")
  private String refundType = null;

  @JsonProperty("createdAt")
  private Instant createdAt = null;;

  @JsonProperty("createdBy") // TODO @NotNull
  private UserResource createdBy = null;

  @JsonProperty("assignedTo")
  private UserResource assignedTo = null;

  @JsonProperty("approvedBy")
  private UserResource approvedBy = null;

  @JsonProperty("approvalTimestamp")
  private Instant approvalTimestamp = null;

  @JsonProperty("handledExternally")
  private Boolean handledExternally = null;

  @JsonProperty("resolved")
  private Boolean resolved = null;

  @JsonProperty("notes")
  private String notes = null;

  @JsonProperty("originalDepositTransactionId")
  private String originalDepositTransactionId = null;

  @JsonProperty("initialRefundMethod")
  private RefundMethodResource initialRefundMethod;

  @JsonProperty("logs")
  private List<RequestLogResource> logs = null;

  @JsonProperty("attachments")
  private List<AttachmentResource> attachments = null;

  @JsonProperty("attempts")
  private List<RefundAttemptResource> refundAttempts = null;

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }
}