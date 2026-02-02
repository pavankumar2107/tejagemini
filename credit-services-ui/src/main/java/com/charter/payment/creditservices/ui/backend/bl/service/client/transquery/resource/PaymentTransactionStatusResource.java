package com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Gets or Sets PaymentTransactionStatus
 */
public enum PaymentTransactionStatusResource {
  PENDING("PENDING"),
    AUTHORIZED("AUTHORIZED"),
    PENDING_CHILDREN("PENDING_CHILDREN"),
    SUBMITTED("SUBMITTED"),
    SUBMITTING("SUBMITTING"),
    PROVIDER("PROVIDER"),
    COMPLETE("COMPLETE"),
    COMPLETE_ERROR("COMPLETE_ERROR"),
    CANCELLED("CANCELLED"),
    INDETERMINATE("INDETERMINATE");

  private String value;

  PaymentTransactionStatusResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static PaymentTransactionStatusResource fromValue(String text) {
    for (PaymentTransactionStatusResource b : PaymentTransactionStatusResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
