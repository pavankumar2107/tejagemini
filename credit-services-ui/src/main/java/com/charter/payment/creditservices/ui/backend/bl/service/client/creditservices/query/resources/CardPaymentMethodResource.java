package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents a Credit/Debit card.
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class CardPaymentMethodResource extends PaymentMethodResource {
  private CardTypeResource cardType = null;
  private CardPaymentMethodExpDateResource expDate = null;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
