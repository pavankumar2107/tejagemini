package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

/**
 * Gets or Sets PaymentMethodStatus
 */
public enum PaymentMethodStatusResource {
  ACTIVE("ACTIVE"),
    INACTIVE("INACTIVE");

  private String value;

  PaymentMethodStatusResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static PaymentMethodStatusResource fromValue(String text) {
    for (PaymentMethodStatusResource b : PaymentMethodStatusResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
