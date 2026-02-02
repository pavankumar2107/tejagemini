package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * CreditCardAuthorizationReversal
 */
@Validated
public class CreditCardAuthorizationReversalResource extends PaymentTransactionResource {
  @JsonProperty("CITMITMessageType")
  private CITMITMessageTypeResource CITMITMessageType = null;

  @JsonProperty("CITRefId")
  private String CITRefId = null;

  @JsonProperty("originalAuthTransaction")
  private CreditCardAuthorizationResource originalAuthTransaction = null;

  @JsonProperty("result")
  private CreditCardAuthorizationReversalResultResource result = null;

  public CreditCardAuthorizationReversalResource CITMITMessageType(CITMITMessageTypeResource CITMITMessageType) {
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

  public CreditCardAuthorizationReversalResource CITRefId(String CITRefId) {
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

  public CreditCardAuthorizationReversalResource originalAuthTransaction(CreditCardAuthorizationResource originalAuthTransaction) {
    this.originalAuthTransaction = originalAuthTransaction;
    return this;
  }

  /**
   * Get originalAuthTransaction
   * @return originalAuthTransaction
  **/

  @Valid
  public CreditCardAuthorizationResource getOriginalAuthTransaction() {
    return originalAuthTransaction;
  }

  public void setOriginalAuthTransaction(CreditCardAuthorizationResource originalAuthTransaction) {
    this.originalAuthTransaction = originalAuthTransaction;
  }

  public CreditCardAuthorizationReversalResource result(CreditCardAuthorizationReversalResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public CreditCardAuthorizationReversalResultResource getResult() {
    return result;
  }

  public void setResult(CreditCardAuthorizationReversalResultResource result) {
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
    CreditCardAuthorizationReversalResource creditCardAuthorizationReversal = (CreditCardAuthorizationReversalResource) o;
    return Objects.equals(this.CITMITMessageType, creditCardAuthorizationReversal.CITMITMessageType) &&
        Objects.equals(this.CITRefId, creditCardAuthorizationReversal.CITRefId) &&
        Objects.equals(this.originalAuthTransaction, creditCardAuthorizationReversal.originalAuthTransaction) &&
        Objects.equals(this.result, creditCardAuthorizationReversal.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(CITMITMessageType, CITRefId, originalAuthTransaction, result, super.hashCode());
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
