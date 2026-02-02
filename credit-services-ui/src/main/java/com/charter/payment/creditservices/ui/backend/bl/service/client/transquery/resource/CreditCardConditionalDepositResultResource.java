package com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDate;
import lombok.EqualsAndHashCode;

/**
 * CreditCardConditionalDepositResult
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CreditCardConditionalDepositResultResource extends PaymentTransactionResultResource {
  @JsonProperty("generatedCITRefId")
  private String generatedCITRefId = null;

  @JsonProperty("authCode")
  private String authCode = null;

  @JsonProperty("token")
  private String token = null;

  @JsonProperty("responseDate")
  private LocalDate responseDate = null;

  private Boolean providerIndicatedPrepaid;

  private Boolean reloadableCard;
}
