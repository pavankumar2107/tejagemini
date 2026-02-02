package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents a Customer&#x27;s EFT account.
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class EFTPaymentMethodResource extends PaymentMethodResource {
  private AccountTypeResource accountType;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
