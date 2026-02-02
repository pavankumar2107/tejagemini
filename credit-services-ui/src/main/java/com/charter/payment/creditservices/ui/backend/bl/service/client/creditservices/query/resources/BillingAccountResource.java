package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * Provides a full representation of a customer&#x27;s billing account.
 */
@Data
public class BillingAccountResource {
  private NameResource name = null;
  private AddressResource address = null;

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}
