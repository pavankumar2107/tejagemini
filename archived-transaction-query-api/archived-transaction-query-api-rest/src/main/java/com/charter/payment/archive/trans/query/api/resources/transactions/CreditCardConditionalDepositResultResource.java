package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDate;

/**
 * CreditCardConditionalDepositResult
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString
public class CreditCardConditionalDepositResultResource extends PaymentTransactionResultResource {
  @JsonProperty("generatedCITRefId")
  private String generatedCITRefId = null;

  @JsonProperty("authCode")
  private String authCode = null;

  @JsonProperty("token")
  private String token = null;

  @JsonProperty("responseDate")
  private LocalDate responseDate = null;
}
