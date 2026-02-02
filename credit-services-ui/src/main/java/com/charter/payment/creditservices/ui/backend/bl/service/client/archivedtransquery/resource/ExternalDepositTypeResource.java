package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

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
