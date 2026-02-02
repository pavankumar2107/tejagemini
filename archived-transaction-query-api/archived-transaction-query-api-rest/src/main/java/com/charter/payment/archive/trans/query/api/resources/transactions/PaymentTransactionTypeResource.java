package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets PaymentTransactionType
 */
public enum PaymentTransactionTypeResource {
    PREPAY("PREPAY"),
    OTP("OTP"),
    OTP_DEBT("OTP_DEBT"),
    RECURRING("RECURRING"),
    FDP("FDP"),
    DPP("DPP"),
    PIA("PIA");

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
