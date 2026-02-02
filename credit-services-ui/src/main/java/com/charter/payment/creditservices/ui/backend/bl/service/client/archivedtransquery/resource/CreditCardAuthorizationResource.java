package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

import java.time.YearMonth;
import java.util.Objects;

/**
 * CreditCardAuthorization
 */
@Validated
public class CreditCardAuthorizationResource extends PaymentTransactionResource {
  @JsonProperty("CITMITMessageType")
  private CITMITMessageTypeResource CITMITMessageType = null;

  @JsonProperty("CITRefId")
  private String CITRefId = null;

  @JsonProperty("paymentMethod")
  private CreditCardPaymentMethodResource paymentMethod = null;

  @JsonProperty("providerName")
  private String providerName = null;

  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("expDate")
  private YearMonth expDate = null;

  @JsonProperty("ccCardVendor")
  private CreditCardTypeResource ccCardVendor = null;

  @JsonProperty("fraudData")
  private CreditCardFraudDetectionDataResource fraudData = null;

  @JsonProperty("billingAddress")
  private AddressResource billingAddress = null;

  @JsonProperty("billingName")
  private NameResource billingName = null;

  @JsonProperty("result")
  private CreditCardAuthorizationResultResource result = null;

  public CreditCardAuthorizationResource CITMITMessageType(CITMITMessageTypeResource CITMITMessageType) {
    this.CITMITMessageType = CITMITMessageType;
    return this;
  }

  /**
   * Get CITMITMessageType
   * @return CITMITMessageType
  **/

  @Valid
  public CITMITMessageTypeResource getCITMITMessageType() {
    return CITMITMessageType;
  }

  public void setCITMITMessageType(CITMITMessageTypeResource CITMITMessageType) {
    this.CITMITMessageType = CITMITMessageType;
  }

  public CreditCardAuthorizationResource CITRefId(String CITRefId) {
    this.CITRefId = CITRefId;
    return this;
  }

  /**
   * Get CITRefId
   * @return CITRefId
  **/

  public String getCITRefId() {
    return CITRefId;
  }

  public void setCITRefId(String CITRefId) {
    this.CITRefId = CITRefId;
  }

  public CreditCardAuthorizationResource paymentMethod(CreditCardPaymentMethodResource paymentMethod) {
    this.paymentMethod = paymentMethod;
    return this;
  }

  /**
   * Get paymentMethod
   * @return paymentMethod
  **/

  @Valid
  public CreditCardPaymentMethodResource getPaymentMethod() {
    return paymentMethod;
  }

  public void setPaymentMethod(CreditCardPaymentMethodResource paymentMethod) {
    this.paymentMethod = paymentMethod;
  }

  public CreditCardAuthorizationResource providerName(String providerName) {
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

  public CreditCardAuthorizationResource amount(BigDecimal amount) {
    this.amount = amount;
    return this;
  }

  /**
   * Get amount
   * @return amount
  **/

  @Valid
  public BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  public CreditCardAuthorizationResource expDate(YearMonth expDate) {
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

  public CreditCardAuthorizationResource ccCardVendor(CreditCardTypeResource ccCardVendor) {
    this.ccCardVendor = ccCardVendor;
    return this;
  }

  /**
   * Get ccCardVendor
   * @return ccCardVendor
  **/

  @Valid
  public CreditCardTypeResource getCCCardVendor() {
    return ccCardVendor;
  }

  public void setCCCardVendor(CreditCardTypeResource ccCardVendor) {
    this.ccCardVendor = ccCardVendor;
  }

  public CreditCardAuthorizationResource fraudData(CreditCardFraudDetectionDataResource fraudData) {
    this.fraudData = fraudData;
    return this;
  }

  /**
   * Get fraudData
   * @return fraudData
  **/

  @Valid
  public CreditCardFraudDetectionDataResource getFraudData() {
    return fraudData;
  }

  public void setFraudData(CreditCardFraudDetectionDataResource fraudData) {
    this.fraudData = fraudData;
  }

  public CreditCardAuthorizationResource billingAddress(AddressResource billingAddress) {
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

  public CreditCardAuthorizationResource billingName(NameResource billingName) {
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

  public CreditCardAuthorizationResource result(CreditCardAuthorizationResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public CreditCardAuthorizationResultResource getResult() {
    return result;
  }

  public void setResult(CreditCardAuthorizationResultResource result) {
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
    CreditCardAuthorizationResource creditCardAuthorization = (CreditCardAuthorizationResource) o;
    return Objects.equals(this.CITMITMessageType, creditCardAuthorization.CITMITMessageType) &&
        Objects.equals(this.CITRefId, creditCardAuthorization.CITRefId) &&
        Objects.equals(this.paymentMethod, creditCardAuthorization.paymentMethod) &&
        Objects.equals(this.providerName, creditCardAuthorization.providerName) &&
        Objects.equals(this.amount, creditCardAuthorization.amount) &&
        Objects.equals(this.expDate, creditCardAuthorization.expDate) &&
        Objects.equals(this.ccCardVendor, creditCardAuthorization.ccCardVendor) &&
        Objects.equals(this.fraudData, creditCardAuthorization.fraudData) &&
        Objects.equals(this.billingAddress, creditCardAuthorization.billingAddress) &&
        Objects.equals(this.billingName, creditCardAuthorization.billingName) &&
        Objects.equals(this.result, creditCardAuthorization.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(CITMITMessageType, CITRefId, paymentMethod, providerName, amount, expDate, ccCardVendor, fraudData, billingAddress, billingName, result, super.hashCode());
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
