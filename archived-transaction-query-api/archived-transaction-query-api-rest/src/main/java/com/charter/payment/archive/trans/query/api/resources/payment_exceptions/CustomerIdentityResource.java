package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CustomerIdentityResource {
  private String billingAccountNumber;
  private String spectrumCoreDivisionId;
  private Long soloAccountNumber;
  private String identity;
}
