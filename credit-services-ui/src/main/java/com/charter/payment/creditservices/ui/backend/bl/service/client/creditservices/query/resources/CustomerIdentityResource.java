package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

@Data
public class CustomerIdentityResource {
  private String billingAccountNumber;
  private String spectrumCoreDivisionId;
  private Long soloAccountNumber;
  private String identity;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
