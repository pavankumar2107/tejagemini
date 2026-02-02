package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

/**
 * Gets or Sets PaymentTransactionType
 */
public enum PaymentTransactionTypeResource {
  PREPAY("PREPAY"),
    OTP("OTP"),
    OTP_DEBT("OTP_DEBT"),
    RECURRING("RECURRING");

  private String value;

  PaymentTransactionTypeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static PaymentTransactionTypeResource fromValue(String text) {
    for (PaymentTransactionTypeResource b : PaymentTransactionTypeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
