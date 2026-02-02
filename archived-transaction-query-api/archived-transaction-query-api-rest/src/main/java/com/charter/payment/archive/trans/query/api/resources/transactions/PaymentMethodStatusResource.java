package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets PaymentMethodStatus
 */
public enum PaymentMethodStatusResource {
  ACTIVE("ACTIVE"),
    INACTIVE("INACTIVE");

  private String value;

  PaymentMethodStatusResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static PaymentMethodStatusResource fromValue(String text) {
    for (PaymentMethodStatusResource b : PaymentMethodStatusResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
