package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.*;
import org.springframework.validation.annotation.Validated;

/**
 * EFTPaymentMethod
 */
@Data
@Validated
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "paymentMethodType", visible = true )
@JsonSubTypes({
  @JsonSubTypes.Type(value = EncryptedEFTPaymentMethodInstanceResource.class, name = "EncryptedEFTPaymentMethodInstance"),
  @JsonSubTypes.Type(value = EFTPaymentMethodInstanceResource.class, name = "EFTPaymentMethodInstance"),
  @JsonSubTypes.Type(value = EFTPaymentMethodRefResource.class, name = "EFTPaymentMethodRef"),
})
@ToString
public class EFTPaymentMethodResource {
  private String paymentMethodId = null;
  private String providerName = null;
  private String accountNumber = null;
}
