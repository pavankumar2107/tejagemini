package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets CreditCardType
 */
public enum CreditCardTypeResource {
  MC("MC"),
    VISA("VISA"),
    DISCOVER("DISCOVER"),
    AMEX("AMEX"),
    CHASENET("CHASENET"),
    CHASENET_DEBIT("CHASENET_DEBIT"),
    PINLESS_DEBIT("PINLESS_DEBIT");

  private String value;

  CreditCardTypeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static CreditCardTypeResource fromValue(String text) {
    for (CreditCardTypeResource b : CreditCardTypeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
