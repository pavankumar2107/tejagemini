package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * PaymentAllocationResource
 */

@Data
public class PaymentAllocationResource {
  private String billerInstance;
  private String billingAccountNumber;
  private BigDecimal amount;
  private BigDecimal originalAmount;
  private String spectrumCoreDivisionId;
  private AdjustmentTypeResource adjustmentType;
  private List<BillerNotificationResource> billerNotifications = new ArrayList<>();
  private List<AllocationReversalResource> reversals = null;

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}
