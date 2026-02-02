package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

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
