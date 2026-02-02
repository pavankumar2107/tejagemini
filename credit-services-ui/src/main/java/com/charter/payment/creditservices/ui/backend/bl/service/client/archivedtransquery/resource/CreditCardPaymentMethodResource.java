package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.Objects;

/**
 * CreditCardPaymentMethod
 */
@Validated
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "paymentMethodType", visible = true)
@JsonSubTypes({
  @JsonSubTypes.Type(value = TokenizedCCPaymentMethodRefResource.class, name = "TokenizedCCPaymentMethodRef"),
  @JsonSubTypes.Type(value = TokenizedCCPaymentMethodInstanceResource.class, name = "TokenizedCCPaymentMethodInstance"),
  @JsonSubTypes.Type(value = SafetechEncCCPaymentMethodResource.class, name = "SafetechEncCCPaymentMethod")
})
public class CreditCardPaymentMethodResource {
  @JsonProperty("paymentMethodId")
  private String paymentMethodId = null;

  @JsonProperty("cardType")
  private CreditCardTypeResource cardType = null;

  @JsonProperty("expDate")
  private YearMonth expDate = null;

  @JsonProperty("providerName")
  private String providerName = null;

  @JsonProperty("cardholderName")
  private String cardholderName = null;

  @JsonProperty("billingZip")
  private String billingZip = null;

  public CreditCardPaymentMethodResource paymentMethodId(String paymentMethodId) {
    this.paymentMethodId = paymentMethodId;
    return this;
  }

  /**
   * Get paymentMethodId
   * @return paymentMethodId
  **/

  public String getPaymentMethodId() {
    return paymentMethodId;
  }

  public void setPaymentMethodId(String paymentMethodId) {
    this.paymentMethodId = paymentMethodId;
  }

  public CreditCardPaymentMethodResource cardType(CreditCardTypeResource cardType) {
    this.cardType = cardType;
    return this;
  }

  /**
   * Get cardType
   * @return cardType
  **/

  @Valid
  public CreditCardTypeResource getCardType() {
    return cardType;
  }

  public void setCardType(CreditCardTypeResource cardType) {
    this.cardType = cardType;
  }

  public CreditCardPaymentMethodResource expDate(YearMonth expDate) {
    this.expDate = expDate;
    return this;
  }

  /**
   * Get expDate
   * @return expDate
  **/

  @Valid
  public YearMonth getExpDate() {
    return expDate;
  }

  public void setExpDate(YearMonth expDate) {
    this.expDate = expDate;
  }

  public CreditCardPaymentMethodResource providerName(String providerName) {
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

  public CreditCardPaymentMethodResource cardholderName(String cardholderName) {
    this.cardholderName = cardholderName;
    return this;
  }

  /**
   * Get cardholderName
   * @return cardholderName
  **/

  public String getCardholderName() {
    return cardholderName;
  }

  public void setCardholderName(String cardholderName) {
    this.cardholderName = cardholderName;
  }

  public CreditCardPaymentMethodResource billingZip(String billingZip) {
    this.billingZip = billingZip;
    return this;
  }

  /**
   * Get billingZip
   * @return billingZip
  **/

  public String getBillingZip() {
    return billingZip;
  }

  public void setBillingZip(String billingZip) {
    this.billingZip = billingZip;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CreditCardPaymentMethodResource creditCardPaymentMethod = (CreditCardPaymentMethodResource) o;
    return Objects.equals(this.paymentMethodId, creditCardPaymentMethod.paymentMethodId) &&
        Objects.equals(this.cardType, creditCardPaymentMethod.cardType) &&
        Objects.equals(this.expDate, creditCardPaymentMethod.expDate) &&
        Objects.equals(this.providerName, creditCardPaymentMethod.providerName) &&
        Objects.equals(this.cardholderName, creditCardPaymentMethod.cardholderName) &&
        Objects.equals(this.billingZip, creditCardPaymentMethod.billingZip);
  }

  @Override
  public int hashCode() {
    return Objects.hash(paymentMethodId, cardType, expDate, providerName, cardholderName, billingZip);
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
