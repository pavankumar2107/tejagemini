package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

/**
 * Gets or Sets CashRefundMethod
 */
public enum CashRefundMethodResource {
  GIFT_CARD("GIFT_CARD"),
    CHECK("CHECK");

  private String value;

  CashRefundMethodResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static CashRefundMethodResource fromValue(String text) {
    for (CashRefundMethodResource b : CashRefundMethodResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
