package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * PaymentTransactionResult
 */
@Validated
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "paymentResultType", visible = true )
@JsonSubTypes({
  @JsonSubTypes.Type(value = CreditCardValidationResultResource.class, name = "CreditCardValidationResult"),
  @JsonSubTypes.Type(value = CreditCardDepositResultResource.class, name = "CreditCardDepositResult"),
  @JsonSubTypes.Type(value = CashDepositResultResource.class, name = "CashDepositResult"),
  @JsonSubTypes.Type(value = CashRefundResultResource.class, name = "CashRefundResult"),
  @JsonSubTypes.Type(value = CreditCardConditionalDepositResultResource.class, name = "CreditCardConditionalDepositResult"),
  @JsonSubTypes.Type(value = CreditCardTokenizeResultResource.class, name = "CreditCardTokenizeResult"),
  @JsonSubTypes.Type(value = EFTDepositResultResource.class, name = "EFTDepositResult"),
  @JsonSubTypes.Type(value = CreditCardRefundResultResource.class, name = "CreditCardRefundResult"),
  @JsonSubTypes.Type(value = CreditCardAuthorizationReversalResultResource.class, name = "CreditCardAuthorizationReversalResult"),
  @JsonSubTypes.Type(value = EFTValidationResultResource.class, name = "EFTValidationResult"),
  @JsonSubTypes.Type(value = EFTConditionalDepositResultResource.class, name = "EFTConditionalDepositResult"),
  @JsonSubTypes.Type(value = CreditCardAuthorizationResultResource.class, name = "CreditCardAuthorizationResult"),
  @JsonSubTypes.Type(value = EFTRefundResultResource.class, name = "EFTRefundResult"),
  @JsonSubTypes.Type(value = ExternallyCapturedDepositResultResource.class, name = "ExternallyCapturedDepositResult"),
})
public abstract class PaymentTransactionResultResource {
  @JsonProperty("transactionId")
  private String transactionId = null;

  @JsonProperty("paymentResultType")
  private String paymentResultType = null;

  @JsonProperty("responseCode")
  private TransactionResponseCodeResource responseCode = null;

  @JsonProperty("providerResponseCode")
  private String providerResponseCode = null;

  @JsonProperty("providerMessage")
  private String providerMessage = null;

  @JsonProperty("reasonText")
  private String reasonText;

  @JsonProperty("timestamp")
  private Instant timestamp = null;

  public PaymentTransactionResultResource transactionId(String transactionId) {
    this.transactionId = transactionId;
    return this;
  }

  /**
   * Get transactionId
   * @return transactionId
   **/

  public String getTransactionId() {
    return transactionId;
  }

  public void setTransactionId(String transactionId) {
    this.transactionId = transactionId;
  }

  public PaymentTransactionResultResource paymentResultType(String paymentResultType) {
    this.paymentResultType = paymentResultType;
    return this;
  }

  /**
   * Get paymentResultType
   * @return paymentResultType
   **/
  @NotNull

  public String getPaymentResultType() {
    return paymentResultType;
  }

  public void setPaymentResultType(String paymentResultType) {
    this.paymentResultType = paymentResultType;
  }

  public PaymentTransactionResultResource responseCode(TransactionResponseCodeResource responseCode) {
    this.responseCode = responseCode;
    return this;
  }

  /**
   * Get responseCode
   * @return responseCode
   **/

  @Valid
  public TransactionResponseCodeResource getResponseCode() {
    return responseCode;
  }

  public void setResponseCode(TransactionResponseCodeResource responseCode) {
    this.responseCode = responseCode;
  }

  public PaymentTransactionResultResource providerResponseCode(String providerResponseCode) {
    this.providerResponseCode = providerResponseCode;
    return this;
  }

  /**
   * Get providerResponseCode
   * @return providerResponseCode
   **/

  public String getProviderResponseCode() {
    return providerResponseCode;
  }

  public void setProviderResponseCode(String providerResponseCode) {
    this.providerResponseCode = providerResponseCode;
  }

  public PaymentTransactionResultResource providerMessage(String providerMessage) {
    this.providerMessage = providerMessage;
    return this;
  }

  /**
   * Get providerMessage
   * @return providerMessage
   **/

  public String getProviderMessage() {
    return providerMessage;
  }

  public void setProviderMessage(String providerMessage) {
    this.providerMessage = providerMessage;
  }

  public PaymentTransactionResultResource timestamp(Instant timestamp) {
    this.timestamp = timestamp;
    return this;
  }

  /**
   * Get timestamp
   * @return timestamp
   **/

  @Valid
  public Instant getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(Instant timestamp) {
    this.timestamp = timestamp;
  }

  public String getReasonText() {
    return reasonText;
  }

  public void setReasonText(String reasonText) {
    this.reasonText = reasonText;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    PaymentTransactionResultResource paymentTransactionResult = (PaymentTransactionResultResource) o;
    return Objects.equals(this.transactionId, paymentTransactionResult.transactionId) &&
            Objects.equals(this.paymentResultType, paymentTransactionResult.paymentResultType) &&
            Objects.equals(this.responseCode, paymentTransactionResult.responseCode) &&
            Objects.equals(this.providerResponseCode, paymentTransactionResult.providerResponseCode) &&
            Objects.equals(this.providerMessage, paymentTransactionResult.providerMessage) &&
            Objects.equals(this.timestamp, paymentTransactionResult.timestamp);
  }

  @Override
  public int hashCode() {
    return Objects.hash(transactionId, paymentResultType, responseCode, providerResponseCode, providerMessage, timestamp);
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
