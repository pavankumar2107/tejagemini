package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

/**
 * Provides a full representation of a customer&#x27;s billing account.
 */
@Data
@ToString
public class BillingAccountResource {
  private NameResource name = null;
  private AddressResource address = null;
}
