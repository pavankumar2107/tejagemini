package com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.LocalDate;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * CreditCardAuthorizationResult
 */
@Data
@Validated
public class CreditCardAuthorizationResultResource extends PaymentTransactionResultResource {
  @JsonProperty("token")
  private String token = null;

  @JsonProperty("authDate")
  private LocalDate authDate = null;

  @JsonProperty("authCode")
  private String authCode = null;

  @JsonProperty("cvvResponseCode")
  private CVVResponseCodeResource cvvResponseCode = null;

  @JsonProperty("avsResponseCode")
  private AVSResponseCodeResource avsResponseCode = null;

  @JsonProperty("pinlessDebit")
  private Boolean pinlessDebit = null;

  @JsonProperty("generatedCITRefId")
  private String generatedCITRefId = null;

  @JsonProperty("providerAttributes")
  private ProviderAttributesResource providerAttributes = null;

  @JsonProperty("enhancedProcessing")
  private EnhancedTransactionProcessingTypeResource enhancedProcessing = null;

  private Boolean providerIndicatedPrepaid;

  private Boolean reloadableCard;

  public CreditCardAuthorizationResultResource token(String token) {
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

  public CreditCardAuthorizationResultResource authDate(LocalDate authDate) {
    this.authDate = authDate;
    return this;
  }

  /**
   * Get authDate
   * @return authDate
  **/

  @Valid
  public LocalDate getAuthDate() {
    return authDate;
  }

  public void setAuthDate(LocalDate authDate) {
    this.authDate = authDate;
  }

  public CreditCardAuthorizationResultResource authCode(String authCode) {
    this.authCode = authCode;
    return this;
  }

  /**
   * Get authCode
   * @return authCode
  **/

  public String getAuthCode() {
    return authCode;
  }

  public void setAuthCode(String authCode) {
    this.authCode = authCode;
  }

  public CreditCardAuthorizationResultResource cvvResponseCode(CVVResponseCodeResource cvvResponseCode) {
    this.cvvResponseCode = cvvResponseCode;
    return this;
  }

  /**
   * Get cvvResponseCode
   * @return cvvResponseCode
  **/

  @Valid
  public CVVResponseCodeResource getCvvResponseCode() {
    return cvvResponseCode;
  }

  public void setCvvResponseCode(CVVResponseCodeResource cvvResponseCode) {
    this.cvvResponseCode = cvvResponseCode;
  }

  public CreditCardAuthorizationResultResource avsResponseCode(AVSResponseCodeResource avsResponseCode) {
    this.avsResponseCode = avsResponseCode;
    return this;
  }

  /**
   * Get avsResponseCode
   * @return avsResponseCode
  **/

  @Valid
  public AVSResponseCodeResource getAvsResponseCode() {
    return avsResponseCode;
  }

  public void setAvsResponseCode(AVSResponseCodeResource avsResponseCode) {
    this.avsResponseCode = avsResponseCode;
  }

  public CreditCardAuthorizationResultResource pinlessDebit(Boolean pinlessDebit) {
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

  public CreditCardAuthorizationResultResource generatedCITRefId(String generatedCITRefId) {
    this.generatedCITRefId = generatedCITRefId;
    return this;
  }

  /**
   * Get generatedCITRefId
   * @return generatedCITRefId
  **/

  public String getGeneratedCITRefId() {
    return generatedCITRefId;
  }

  public void setGeneratedCITRefId(String generatedCITRefId) {
    this.generatedCITRefId = generatedCITRefId;
  }

  public CreditCardAuthorizationResultResource providerAttributes(ProviderAttributesResource providerAttributes) {
    this.providerAttributes = providerAttributes;
    return this;
  }

  /**
   * Get providerAttributes
   * @return providerAttributes
  **/

  @Valid
  public ProviderAttributesResource getProviderAttributes() {
    return providerAttributes;
  }

  public void setProviderAttributes(ProviderAttributesResource providerAttributes) {
    this.providerAttributes = providerAttributes;
  }

  public CreditCardAuthorizationResultResource enhancedProcessing(EnhancedTransactionProcessingTypeResource enhancedProcessing) {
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


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CreditCardAuthorizationResultResource creditCardAuthorizationResult = (CreditCardAuthorizationResultResource) o;
    return Objects.equals(this.token, creditCardAuthorizationResult.token) &&
        Objects.equals(this.authDate, creditCardAuthorizationResult.authDate) &&
        Objects.equals(this.authCode, creditCardAuthorizationResult.authCode) &&
        Objects.equals(this.cvvResponseCode, creditCardAuthorizationResult.cvvResponseCode) &&
        Objects.equals(this.avsResponseCode, creditCardAuthorizationResult.avsResponseCode) &&
        Objects.equals(this.pinlessDebit, creditCardAuthorizationResult.pinlessDebit) &&
        Objects.equals(this.generatedCITRefId, creditCardAuthorizationResult.generatedCITRefId) &&
        Objects.equals(this.providerAttributes, creditCardAuthorizationResult.providerAttributes) &&
        Objects.equals(this.enhancedProcessing, creditCardAuthorizationResult.enhancedProcessing) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(token, authDate, authCode, cvvResponseCode, avsResponseCode, pinlessDebit, generatedCITRefId, providerAttributes, enhancedProcessing, super.hashCode());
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
