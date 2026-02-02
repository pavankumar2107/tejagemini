package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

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
