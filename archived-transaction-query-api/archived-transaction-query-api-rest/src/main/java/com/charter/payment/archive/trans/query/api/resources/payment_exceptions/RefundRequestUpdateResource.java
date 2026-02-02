package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;


import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Used to update an existing refund request.
 */

@Data
@ToString
public class RefundRequestUpdateResource {
  private String refundRequestId;
  private BillingAccountResource billingAccountResource;
  private BigDecimal amount;
  private String orderNumber;
  private String channel;
  private String channelTransactionId;
  private PaymentExceptionsStatusResource status;
  private RefundMethodResource initialRefundMethod;
  private RefundTypeResource refundType;
  private PaymentMethodResource paymentMethod;
  private UserResource assignedTo;
  private UserResource approvedBy;
  private OffsetDateTime approvalTimestamp;
  private Boolean handledExternally;
  private String notes;
  private String originalDepositTransactionId;
  private String refundReason;
  private String refundReasonCode;
  private String refundRequestType;
  private List<PaymentAllocationResource> paymentAllocations;
  private List<RequestLogResource> logs;
  private List<AttachmentResource> attachments;
}
