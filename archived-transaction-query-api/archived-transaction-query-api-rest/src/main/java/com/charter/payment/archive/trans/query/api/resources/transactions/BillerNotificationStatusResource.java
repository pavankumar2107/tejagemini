package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets BillerNotificationStatus
 */
public enum BillerNotificationStatusResource {
  PENDING("PENDING"),
    NOTIFIED("NOTIFIED"),
    WAITING("WAITING"),
    FAILED("FAILED"),
    SKIPPED("SKIPPED");

  private String value;

  BillerNotificationStatusResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static BillerNotificationStatusResource fromValue(String text) {
    for (BillerNotificationStatusResource b : BillerNotificationStatusResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
