package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Represents a Credit/Debit card.
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ToString
public class CardPaymentMethodResource extends PaymentMethodResource {
  private CardTypeResource cardType = null;
  private CardPaymentMethodExpDateResource expDate = null;
}
