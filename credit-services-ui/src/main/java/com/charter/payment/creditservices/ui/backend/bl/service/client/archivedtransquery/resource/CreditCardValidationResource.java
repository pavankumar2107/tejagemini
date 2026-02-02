package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * EFTValidation
 */
@Validated
public class CreditCardValidationResource extends PaymentTransactionResource {
  @JsonProperty("paymentMethod")
  private EFTPaymentMethodResource paymentMethod = null;

  @JsonProperty("providerName")
  private String providerName = null;

  @JsonProperty("billingName")
  private NameResource billingName = null;

  @JsonProperty("billingAddress")
  private AddressResource billingAddress = null;

  @JsonProperty("result")
  private EFTValidationResultResource result = null;

  public CreditCardValidationResource paymentMethod(EFTPaymentMethodResource paymentMethod) {
    this.paymentMethod = paymentMethod;
    return this;
  }

  /**
   * Get paymentMethod
   * @return paymentMethod
  **/

  @Valid
  public EFTPaymentMethodResource getPaymentMethod() {
    return paymentMethod;
  }

  public void setPaymentMethod(EFTPaymentMethodResource paymentMethod) {
    this.paymentMethod = paymentMethod;
  }

  public CreditCardValidationResource providerName(String providerName) {
    this.providerName = providerName;
    return this;
  }

  /**
   * Get providerName
   * @return providerName
  **/

  public String getProviderName() {
    return providerName;
  }

  public void setProviderName(String providerName) {
    this.providerName = providerName;
  }

  public CreditCardValidationResource billingName(NameResource billingName) {
    this.billingName = billingName;
    return this;
  }

  /**
   * Get billingName
   * @return billingName
  **/

  @Valid
  public NameResource getBillingName() {
    return billingName;
  }

  public void setBillingName(NameResource billingName) {
    this.billingName = billingName;
  }

  public CreditCardValidationResource billingAddress(AddressResource billingAddress) {
    this.billingAddress = billingAddress;
    return this;
  }

  /**
   * Get billingAddress
   * @return billingAddress
  **/

  @Valid
  public AddressResource getBillingAddress() {
    return billingAddress;
  }

  public void setBillingAddress(AddressResource billingAddress) {
    this.billingAddress = billingAddress;
  }

  public CreditCardValidationResource result(EFTValidationResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public EFTValidationResultResource getResult() {
    return result;
  }

  public void setResult(EFTValidationResultResource result) {
    this.result = result;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CreditCardValidationResource efTValidation = (CreditCardValidationResource) o;
    return Objects.equals(this.paymentMethod, efTValidation.paymentMethod) &&
        Objects.equals(this.providerName, efTValidation.providerName) &&
        Objects.equals(this.billingName, efTValidation.billingName) &&
        Objects.equals(this.billingAddress, efTValidation.billingAddress) &&
        Objects.equals(this.result, efTValidation.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(paymentMethod, providerName, billingName, billingAddress, result, super.hashCode());
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}
