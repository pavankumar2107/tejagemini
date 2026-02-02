package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * PaymentMethod
 */

@Data
public class PaymentMethodResource {
  private String lastFour;
  private String accountHolderName;
  private String paymentMethodType;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
