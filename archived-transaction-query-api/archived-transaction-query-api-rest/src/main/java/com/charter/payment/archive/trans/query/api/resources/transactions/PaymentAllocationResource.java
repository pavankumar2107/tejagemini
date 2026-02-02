package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

/**
 * PaymentAllocation
 */
@Builder
@Data
@ToString
public class PaymentAllocationResource {
  private String billerInstance = null;
  private String billerTransactionId = null;
  private String billingAccountNumber = null;
  private String spectrumCoreDivisionId = null;
  private Long soloAccountNumber = null;
  private String subAccountNumber = null;
  private BigDecimal amount = null;
  private BigDecimal originalAmount = null;
  private List<BillerNotificationResource> billerNotifications = null;
}
