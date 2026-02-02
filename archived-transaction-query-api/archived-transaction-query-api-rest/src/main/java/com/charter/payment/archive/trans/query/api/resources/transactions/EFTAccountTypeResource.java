package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets EFTAccountType
 */
public enum EFTAccountTypeResource {
  CHECKING("CHECKING"),
    SAVINGS("SAVINGS"),
    COMMERCIAL("COMMERCIAL");

  private String value;

  EFTAccountTypeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static EFTAccountTypeResource fromValue(String text) {
    for (EFTAccountTypeResource b : EFTAccountTypeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
