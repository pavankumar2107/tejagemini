package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

/**
 * PaymentMethod
 */

@Data
@ToString
public class PaymentMethodResource {
  private String lastFour;
  private String accountHolderName;
  private String paymentMethodType;
}
