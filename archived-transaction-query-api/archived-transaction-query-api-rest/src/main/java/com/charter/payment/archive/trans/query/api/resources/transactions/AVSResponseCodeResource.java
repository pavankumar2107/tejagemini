package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets AVSResponseCode
 */
public enum AVSResponseCodeResource {
  PASS ("PASS"),
  FAIL ("FAIL"),
  NOT_PERFORMED ( "NOT_PERFORMED");

  private String value;

  AVSResponseCodeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static AVSResponseCodeResource fromValue(String text) {
    for (AVSResponseCodeResource b : AVSResponseCodeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
