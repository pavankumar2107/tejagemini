package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * CreditCardValidationResult
 */
@Validated
public class CreditCardValidationResultResource extends PaymentTransactionResultResource {
  @JsonProperty("token")
  private String token = null;

  @JsonProperty("cvvResponseCode")
  private CVVResponseCodeResource cvvResponseCode = null;

  @JsonProperty("avsResponseCode")
  private AVSResponseCodeResource avsResponseCode = null;

  @JsonProperty("pinlessDebit")
  private Boolean pinlessDebit = null;

  @JsonProperty("generatedCITRefId")
  private String generatedCITRefId = null;

  @JsonProperty("enhancedProcessing")
  private EnhancedTransactionProcessingTypeResource enhancedProcessing = null;

  public CreditCardValidationResultResource token(String token) {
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

  public CreditCardValidationResultResource cvvResponseCode(CVVResponseCodeResource cvvResponseCode) {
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

  public CreditCardValidationResultResource avsResponseCode(AVSResponseCodeResource avsResponseCode) {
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

  public CreditCardValidationResultResource pinlessDebit(Boolean pinlessDebit) {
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

  public CreditCardValidationResultResource generatedCITRefId(String generatedCITRefId) {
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

  public CreditCardValidationResultResource enhancedProcessing(EnhancedTransactionProcessingTypeResource enhancedProcessing) {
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
    CreditCardValidationResultResource creditCardValidationResult = (CreditCardValidationResultResource) o;
    return Objects.equals(this.token, creditCardValidationResult.token) &&
        Objects.equals(this.cvvResponseCode, creditCardValidationResult.cvvResponseCode) &&
        Objects.equals(this.avsResponseCode, creditCardValidationResult.avsResponseCode) &&
        Objects.equals(this.pinlessDebit, creditCardValidationResult.pinlessDebit) &&
        Objects.equals(this.generatedCITRefId, creditCardValidationResult.generatedCITRefId) &&
        Objects.equals(this.enhancedProcessing, creditCardValidationResult.enhancedProcessing) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(token, cvvResponseCode, avsResponseCode, pinlessDebit, generatedCITRefId, enhancedProcessing, super.hashCode());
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
