package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets ExternalDepositType
 */
public enum ExternalDepositTypeResource {
    CASH("CASH"),
    CHECK("CHECK"),
    CC("CC"),
    EFT("EFT"),
    MONEY_ORDER("MONEY_ORDER");

  private String value;

  ExternalDepositTypeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static ExternalDepositTypeResource fromValue(String text) {
    for (ExternalDepositTypeResource b : ExternalDepositTypeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
