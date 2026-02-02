package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.YearMonth;
import java.util.Objects;

/**
 * TokenizedCCPaymentMethodInstance
 */
@Validated
@ToString
public class TokenizedCCPaymentMethodInstanceResource extends CreditCardPaymentMethodResource {
  @JsonProperty("token")
  private String token = null;

  @JsonProperty("pinlessDebit")
  private Boolean pinlessDebit = null;

  @JsonProperty("enhancedProcessing")
  private EnhancedTransactionProcessingTypeResource enhancedProcessing = null;

  @JsonProperty("lastCITTransId")
  private String lastCITTransId = null;

  @JsonProperty("providerAttr1")
  private String providerAttr1 = null;

  @JsonProperty("providerAttr2")
  private String providerAttr2 = null;

  @JsonProperty("version")
  private Integer version = null;

  @JsonProperty("pymtMethodStatus")
  private PaymentMethodStatusResource pymtMethodStatus = null;

  TokenizedCCPaymentMethodInstanceResource(String paymentMethodId, CreditCardTypeResource cardType, YearMonth expDate, String providerName, String cardholderName, String billingZip) {
    super(paymentMethodId, cardType, expDate, providerName, cardholderName, billingZip);
  }

  public TokenizedCCPaymentMethodInstanceResource token(String token) {
    this.token = token;
    return this;
  }

  /**
   * Get token
   * @return token
  **/

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public TokenizedCCPaymentMethodInstanceResource pinlessDebit(Boolean pinlessDebit) {
    this.pinlessDebit = pinlessDebit;
    return this;
  }

  /**
   * Get pinlessDebit
   * @return pinlessDebit
  **/

  public Boolean isPinlessDebit() {
    return pinlessDebit;
  }

  public void setPinlessDebit(Boolean pinlessDebit) {
    this.pinlessDebit = pinlessDebit;
  }

  public TokenizedCCPaymentMethodInstanceResource enhancedProcessing(EnhancedTransactionProcessingTypeResource enhancedProcessing) {
    this.enhancedProcessing = enhancedProcessing;
    return this;
  }

  /**
   * Get enhancedProcessing
   * @return enhancedProcessing
  **/

  @Valid
  public EnhancedTransactionProcessingTypeResource getEnhancedProcessing() {
    return enhancedProcessing;
  }

  public void setEnhancedProcessing(EnhancedTransactionProcessingTypeResource enhancedProcessing) {
    this.enhancedProcessing = enhancedProcessing;
  }

  public TokenizedCCPaymentMethodInstanceResource lastCITTransId(String lastCITTransId) {
    this.lastCITTransId = lastCITTransId;
    return this;
  }

  /**
   * Get lastCITTransId
   * @return lastCITTransId
  **/

  public String getLastCITTransId() {
    return lastCITTransId;
  }

  public void setLastCITTransId(String lastCITTransId) {
    this.lastCITTransId = lastCITTransId;
  }

  public TokenizedCCPaymentMethodInstanceResource providerAttr1(String providerAttr1) {
    this.providerAttr1 = providerAttr1;
    return this;
  }

  /**
   * Get providerAttr1
   * @return providerAttr1
  **/

  public String getProviderAttr1() {
    return providerAttr1;
  }

  public void setProviderAttr1(String providerAttr1) {
    this.providerAttr1 = providerAttr1;
  }

  public TokenizedCCPaymentMethodInstanceResource providerAttr2(String providerAttr2) {
    this.providerAttr2 = providerAttr2;
    return this;
  }

  /**
   * Get providerAttr2
   * @return providerAttr2
  **/

  public String getProviderAttr2() {
    return providerAttr2;
  }

  public void setProviderAttr2(String providerAttr2) {
    this.providerAttr2 = providerAttr2;
  }

  public TokenizedCCPaymentMethodInstanceResource version(Integer version) {
    this.version = version;
    return this;
  }

  /**
   * Get version
   * @return version
  **/

  public Integer getVersion() {
    return version;
  }

  public void setVersion(Integer version) {
    this.version = version;
  }

  public TokenizedCCPaymentMethodInstanceResource pymtMethodStatus(PaymentMethodStatusResource pymtMethodStatus) {
    this.pymtMethodStatus = pymtMethodStatus;
    return this;
  }

  /**
   * Get pymtMethodStatus
   * @return pymtMethodStatus
  **/

  @Valid
  public PaymentMethodStatusResource getPymtMethodStatus() {
    return pymtMethodStatus;
  }

  public void setPymtMethodStatus(PaymentMethodStatusResource pymtMethodStatus) {
    this.pymtMethodStatus = pymtMethodStatus;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TokenizedCCPaymentMethodInstanceResource tokenizedCCPaymentMethodInstance = (TokenizedCCPaymentMethodInstanceResource) o;
    return Objects.equals(this.token, tokenizedCCPaymentMethodInstance.token) &&
        Objects.equals(this.pinlessDebit, tokenizedCCPaymentMethodInstance.pinlessDebit) &&
        Objects.equals(this.enhancedProcessing, tokenizedCCPaymentMethodInstance.enhancedProcessing) &&
        Objects.equals(this.lastCITTransId, tokenizedCCPaymentMethodInstance.lastCITTransId) &&
        Objects.equals(this.providerAttr1, tokenizedCCPaymentMethodInstance.providerAttr1) &&
        Objects.equals(this.providerAttr2, tokenizedCCPaymentMethodInstance.providerAttr2) &&
        Objects.equals(this.version, tokenizedCCPaymentMethodInstance.version) &&
        Objects.equals(this.pymtMethodStatus, tokenizedCCPaymentMethodInstance.pymtMethodStatus) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(token, pinlessDebit, enhancedProcessing, lastCITTransId, providerAttr1, providerAttr2, version, pymtMethodStatus, super.hashCode());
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
