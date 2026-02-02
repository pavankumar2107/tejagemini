package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Gets or Sets TransactionResponseCode
 */
public enum TransactionResponseCodeResource {
  PASS("PASS"),
  ACCOUNT_INVALID ("ACCOUNT_INVALID"),
  ACCOUNT_DATA ("ACCOUNT_DATA"),
  CC_CVV_MISMATCH ("CC_CVV_MISMATCH"),
  CC_AVS_MISMATCH ("CC_AVS_MISMATCH"),
  CC_FRAUD ("CC_FRAUD"),
  HARD_DECLINE ("HARD_DECLINE"),
  SOFT_DECLINE ("SOFT_DECLINE"),
  BAD_ENCRYPTION ("BAD_ENCRYPTION"),
  INVALID_REQUEST ("INVALID_REQUEST"),
  SYS_ERROR ("SYS_ERROR"),  // e.g. duplicate id, already processed, etc.
  PROVIDER_SERVICE_ERROR("PROVIDER_SERVICE_ERROR");


  private String value;

  TransactionResponseCodeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static TransactionResponseCodeResource fromValue(String text) {
    for (TransactionResponseCodeResource b : TransactionResponseCodeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
