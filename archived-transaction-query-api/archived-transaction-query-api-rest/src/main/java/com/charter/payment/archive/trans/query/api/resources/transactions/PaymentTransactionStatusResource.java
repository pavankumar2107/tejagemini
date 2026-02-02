package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets PaymentTransactionStatus
 */
public enum PaymentTransactionStatusResource {
  PENDING("PENDING"),
    AUTHORIZED("AUTHORIZED"),
    PENDING_CHILDREN("PENDING_CHILDREN"),
    SUBMITTED("SUBMITTED"),
    SUBMITTING("SUBMITTING"),
    PROVIDER("PROVIDER"),
    COMPLETE("COMPLETE"),
    COMPLETE_ERROR("COMPLETE_ERROR"),
    CANCELLED("CANCELLED"),
    INDETERMINATE("INDETERMINATE");

  private String value;

  PaymentTransactionStatusResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static PaymentTransactionStatusResource fromValue(String text) {
    for (PaymentTransactionStatusResource b : PaymentTransactionStatusResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
