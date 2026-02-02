package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

/**
 * PaymentAllocation
 */
@Data
public class PaymentAllocationResource {
  private String billerInstance = null;
  private String billerTransactionId = null;
  private String billingAccountNumber = null;
  private String spectrumCoreDivisionId = null;
  private BigDecimal soloAccountNumber = null;
  private String subAccountNumber = null;
  private BigDecimal amount = null;
  private BigDecimal originalAmount = null;
  private List<BillerNotificationResource> billerNotifications = null;

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }
}
