package com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * EFTPaymentMethod
 */
@Data
@Validated
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "paymentMethodType", visible = true )
@JsonSubTypes({
  @JsonSubTypes.Type(value = EncryptedEFTPaymentMethodInstanceResource.class, name = "EncryptedEFTPaymentMethodInstance"),
  @JsonSubTypes.Type(value = EFTPaymentMethodInstanceResource.class, name = "EFTPaymentMethodInstance"),
  @JsonSubTypes.Type(value = EFTPaymentMethodRefResource.class, name = "EFTPaymentMethodRef"),
})
public class EFTPaymentMethodResource {
  private String paymentMethodId = null;
  private String providerName = null;
  private String accountNumber = null;

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }
}
