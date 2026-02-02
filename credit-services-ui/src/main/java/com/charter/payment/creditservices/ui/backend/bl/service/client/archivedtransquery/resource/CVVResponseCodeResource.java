package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets CVVResponseCode
 */
public enum CVVResponseCodeResource {
  PASS ("PASS"),
  FAIL ("FAIL"),
  NOT_PERFORMED ("NOT_PERFORMED");

  private String value;

  CVVResponseCodeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static CVVResponseCodeResource fromValue(String text) {
    for (CVVResponseCodeResource b : CVVResponseCodeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
