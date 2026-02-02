package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

/**
 * Gets or Sets BillerNotificationType
 */
public enum BillerNotificationTypeResource {
  NEW("NEW"),
  CANCEL("CANCEL"),
    SETTLEMENT("SETTLEMENT"),
    FAILURE("FAILURE");

  private String value;

  BillerNotificationTypeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static BillerNotificationTypeResource fromValue(String text) {
    for (BillerNotificationTypeResource b : BillerNotificationTypeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
