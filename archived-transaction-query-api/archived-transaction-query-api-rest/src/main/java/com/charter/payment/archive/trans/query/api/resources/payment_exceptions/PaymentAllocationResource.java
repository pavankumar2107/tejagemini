package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * PaymentAllocationResource
 */

@Data
@ToString
@Builder
public class PaymentAllocationResource {
  private String billerInstance;
  private String billingAccountNumber;
  private BigDecimal amount;
  private BigDecimal originalAmount;
  private String spectrumCoreDivisionId;
  private AdjustmentTypeResource adjustmentType;
  private List<BillerNotificationResource> billerNotifications = new ArrayList<>();
  private List<AllocationReversalResource> reversals = null;
}
