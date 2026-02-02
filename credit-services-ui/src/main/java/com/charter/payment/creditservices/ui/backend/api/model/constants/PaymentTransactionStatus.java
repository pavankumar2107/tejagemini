package com.charter.payment.creditservices.ui.backend.api.model.constants;

public enum PaymentTransactionStatus {
  PENDING,
  AUTHORIZED,
  PENDING_CHILDREN,
  SUBMITTED,
  SUBMITTING,
  PROVIDER,
  COMPLETE,
  COMPLETE_ERROR,
  CANCELLED,
  INDETERMINATE
}
