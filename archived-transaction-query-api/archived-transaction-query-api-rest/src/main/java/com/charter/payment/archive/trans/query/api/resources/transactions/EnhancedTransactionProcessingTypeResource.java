package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets EnhancedTransactionProcessingType
 */
public enum EnhancedTransactionProcessingTypeResource {
  LEVEL2("LEVEL2"),
    LEVEL3("LEVEL3"),
    DISCOVER("DISCOVER"),
    NONE("NONE");

  private String value;

  EnhancedTransactionProcessingTypeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static EnhancedTransactionProcessingTypeResource fromValue(String text) {
    for (EnhancedTransactionProcessingTypeResource b : EnhancedTransactionProcessingTypeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
