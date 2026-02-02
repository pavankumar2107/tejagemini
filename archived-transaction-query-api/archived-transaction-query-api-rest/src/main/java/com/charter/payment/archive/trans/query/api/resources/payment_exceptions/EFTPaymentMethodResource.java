package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * Represents a Customer&#x27;s EFT account.
 */

@Data
@EqualsAndHashCode(callSuper = true)
@ToString
public class EFTPaymentMethodResource extends PaymentMethodResource {
  private AccountTypeResource accountType;
}
