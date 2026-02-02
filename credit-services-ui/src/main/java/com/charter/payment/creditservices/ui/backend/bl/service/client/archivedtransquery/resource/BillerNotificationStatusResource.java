package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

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
