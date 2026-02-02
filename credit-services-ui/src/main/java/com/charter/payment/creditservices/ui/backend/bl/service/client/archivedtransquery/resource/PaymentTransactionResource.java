package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.ChargebackRecordResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.MisappliedPaymentRequestResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.RefundRequestResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.ReturnRecordResource;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * PaymentTransaction
 */
@Validated
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "transactionType", visible = true )
@JsonSubTypes({
  @JsonSubTypes.Type(value = CreditCardAuthorizationResource.class, name = "CreditCardAuthorization"),
  @JsonSubTypes.Type(value = CreditCardAuthorizationReversalResource.class, name = "CreditCardAuthorizationReversal"),
  @JsonSubTypes.Type(value = CreditCardValidationResource.class, name = "EFTValidation"),
  @JsonSubTypes.Type(value = CashDepositResource.class, name = "CashDeposit"),
  @JsonSubTypes.Type(value = EFTDepositResource.class, name = "EFTDeposit"),
  @JsonSubTypes.Type(value = CreditCardTokenizeResource.class, name = "CreditCardTokenize"),
  @JsonSubTypes.Type(value = EFTRefundResource.class, name = "EFTRefund"),
  @JsonSubTypes.Type(value = CreditCardValidationResource.class, name = "CreditCardValidation"),
  @JsonSubTypes.Type(value = GenericConditionalDepositResource.class, name = "GenericConditionalDeposit"),
  @JsonSubTypes.Type(value = CashRefundResource.class, name = "CashRefund"),
  @JsonSubTypes.Type(value = CreditCardRefundResource.class, name = "CreditCardRefund"),
  @JsonSubTypes.Type(value = EFTConditionalDepositResource.class, name = "EFTConditionalDeposit"),
  @JsonSubTypes.Type(value = ExternallyCapturedDepositResource.class, name = "ExternallyCapturedDeposit"),
  @JsonSubTypes.Type(value = CreditCardDepositResource.class, name = "CreditCardDeposit"),
  @JsonSubTypes.Type(value = CreditCardConditionalDepositResource.class, name = "CreditCardConditionalDeposit"),
})
public abstract class PaymentTransactionResource {
  @JsonProperty("transactionId")
  private String transactionId = null;

  @JsonProperty("paymentType")
  private PaymentTransactionTypeResource paymentType = null;

  @JsonProperty("customerIdentity")
  private CustomerIdentityResource customerIdentity = null;

  @JsonProperty("agentId")
  private String agentId = null;

  @JsonProperty("orderNumber")
  private String orderNumber = null;

  @JsonProperty("effectiveDate")
  private LocalDate effectiveDate = null;

  @JsonProperty("channel")
  private String channel = null;

  @JsonProperty("channelTransactionId")
  private String channelTransactionId = null;

  @JsonProperty("billerMemo")
  private String billerMemo = null;

  @JsonProperty("providerRefTransId")
  private String providerRefTransId = null;

  @JsonProperty("entryTimestamp")
  private Instant entryTimestamp = null;

  @JsonProperty("receiptTimestamp")
  private Instant receiptTimestamp = null;

  @JsonProperty("processedTimestamp")
  private Instant processedTimestamp = null;

  @JsonProperty("persisted")
  private Boolean persisted = null;

  @JsonProperty("status")
  private PaymentTransactionStatusResource status = null;

  @JsonProperty("authCode")
  private String authCode = null;

  @JsonProperty("maskedAccountNumber")
  private String maskedAccountNumber = null;
  @JsonProperty("paymentOrigin")
  private Map<String, String> paymentOrigin = new HashMap<String, String>();

  List<ChargebackRecordResource> chargebacks;

  List<RefundRequestResource> refunds;

  ReturnRecordResource returnResource;

  List<MisappliedPaymentRequestResource> misappliedPayments;

  private boolean hasChargebacks;
  private boolean hasRefunds;
  private boolean hasReturn;
  private boolean hasMisapplied;

  public boolean isHasChargebacks() {
    return hasChargebacks;
  }

  public void setHasChargebacks(boolean hasChargebacks) {
    this.hasChargebacks = hasChargebacks;
  }

  public boolean isHasRefunds() {
    return hasRefunds;
  }

  public void setHasRefunds(boolean hasRefunds) {
    this.hasRefunds = hasRefunds;
  }

  public boolean isHasReturn() {
    return hasReturn;
  }

  public void setHasReturn(boolean hasReturn) {
    this.hasReturn = hasReturn;
  }

  public boolean isHasMisapplied() {return hasMisapplied;}

  public void setHasMisapplied(boolean hasMisapplied) {this.hasMisapplied = hasMisapplied;}

  public PaymentTransactionResource transactionId(String transactionId) {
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

  public PaymentTransactionResource paymentType(PaymentTransactionTypeResource paymentType) {
    this.paymentType = paymentType;
    return this;
  }

  /**
   * Get paymentType
   * @return paymentType
  **/

  @Valid
  public PaymentTransactionTypeResource getPaymentType() {
    return paymentType;
  }

  public void setPaymentType(PaymentTransactionTypeResource paymentType) {
    this.paymentType = paymentType;
  }

  public PaymentTransactionResource customerIdentity(CustomerIdentityResource customerIdentity) {
    this.customerIdentity = customerIdentity;
    return this;
  }

  /**
   * Get customerIdentity
   * @return customerIdentity
  **/

  @Valid
  public CustomerIdentityResource getCustomerIdentity() {
    if (customerIdentity == null) {
      customerIdentity = new CustomerIdentityResource();
    }
    return customerIdentity;
  }

  public void setCustomerIdentity(CustomerIdentityResource customerIdentity) {
    this.customerIdentity = customerIdentity;
  }

  public PaymentTransactionResource agentId(String agentId) {
    this.agentId = agentId;
    return this;
  }

  /**
   * Get agentId
   * @return agentId
  **/

  public String getAgentId() {
    return agentId;
  }

  public void setAgentId(String agentId) {
    this.agentId = agentId;
  }

  public PaymentTransactionResource orderNumber(String orderNumber) {
    this.orderNumber = orderNumber;
    return this;
  }

  /**
   * Get orderNumber
   * @return orderNumber
  **/

  public String getOrderNumber() {
    return orderNumber;
  }

  public void setOrderNumber(String orderNumber) {
    this.orderNumber = orderNumber;
  }

  public PaymentTransactionResource effectiveDate(LocalDate effectiveDate) {
    this.effectiveDate = effectiveDate;
    return this;
  }

  /**
   * Get effectiveDate
   * @return effectiveDate
  **/

  @Valid
  public LocalDate getEffectiveDate() {
    return effectiveDate;
  }

  public void setEffectiveDate(LocalDate effectiveDate) {
    this.effectiveDate = effectiveDate;
  }

  public PaymentTransactionResource channel(String channel) {
    this.channel = channel;
    return this;
  }

  /**
   * Get channel
   * @return channel
  **/

  public String getChannel() {
    return channel;
  }

  public void setChannel(String channel) {
    this.channel = channel;
  }

  public PaymentTransactionResource channelTransactionId(String channelTransactionId) {
    this.channelTransactionId = channelTransactionId;
    return this;
  }

  /**
   * Get channelTransactionId
   * @return channelTransactionId
  **/

  public String getChannelTransactionId() {
    return channelTransactionId;
  }

  public void setChannelTransactionId(String channelTransactionId) {
    this.channelTransactionId = channelTransactionId;
  }

  public PaymentTransactionResource billerMemo(String billerMemo) {
    this.billerMemo = billerMemo;
    return this;
  }

  /**
   * Get billerMemo
   * @return billerMemo
  **/

  public String getBillerMemo() {
    return billerMemo;
  }

  public void setBillerMemo(String billerMemo) {
    this.billerMemo = billerMemo;
  }

  public PaymentTransactionResource providerRefTransId(String providerRefTransId) {
    this.providerRefTransId = providerRefTransId;
    return this;
  }

  /**
   * Get providerRefTransId
   * @return providerRefTransId
  **/

  public String getProviderRefTransId() {
    return providerRefTransId;
  }

  public void setProviderRefTransId(String providerRefTransId) {
    this.providerRefTransId = providerRefTransId;
  }

  public PaymentTransactionResource receiptTimestamp(Instant receiptTimestamp) {
    this.receiptTimestamp = receiptTimestamp;
    return this;
  }

    public Instant getEntryTimestamp() {
        return entryTimestamp;
    }

    public void setEntryTimestamp(Instant entryTimestamp) {
        this.entryTimestamp = entryTimestamp;
    }

    /**
   * Get receiptTimestamp
   * @return receiptTimestamp
  **/

  @Valid
  public Instant getReceiptTimestamp() {
    return receiptTimestamp;
  }

  public void setReceiptTimestamp(Instant receiptTimestamp) {
    this.receiptTimestamp = receiptTimestamp;
  }

  public PaymentTransactionResource processedTimestamp(Instant processedTimestamp) {
    this.processedTimestamp = processedTimestamp;
    return this;
  }

  /**
   * Get processedTimestamp
   * @return processedTimestamp
  **/

  @Valid
  public Instant getProcessedTimestamp() {
    return processedTimestamp;
  }

  public void setProcessedTimestamp(Instant processedTimestamp) {
    this.processedTimestamp = processedTimestamp;
  }

  public PaymentTransactionResource persisted(Boolean persisted) {
    this.persisted = persisted;
    return this;
  }

  /**
   * Get persisted
   * @return persisted
  **/

  public Boolean isPersisted() {
    return persisted;
  }

  public void setPersisted(Boolean persisted) {
    this.persisted = persisted;
  }

  public PaymentTransactionResource status(PaymentTransactionStatusResource status) {
    this.status = status;
    return this;
  }

  /**
   * Get status
   * @return status
  **/

  @Valid
  public PaymentTransactionStatusResource getStatus() {
    return status;
  }

  public void setStatus(PaymentTransactionStatusResource status) {
    this.status = status;
  }

  public PaymentTransactionResource authCode(String authCode) {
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

  public PaymentTransactionResource maskedAccountNumber(String maskedAccountNumber) {
    this.maskedAccountNumber = maskedAccountNumber;
    return this;
  }

  /**
   * Get maskedAccountNumber
   * @return maskedAccountNumber
  **/

  public String getMaskedAccountNumber() {
    return maskedAccountNumber;
  }

  public void setMaskedAccountNumber(String maskedAccountNumber) {
    this.maskedAccountNumber = maskedAccountNumber;
  }

  public PaymentTransactionResource paymentOrigin(Map<String, String> paymentOrigin) {
    this.paymentOrigin = paymentOrigin;
    return this;
  }

  /**
   * Get paymentOrigin
   * @return paymentOrigin
   **/
  public Map<String, String> getPaymentOrigin() {
    return this.paymentOrigin;
  }

  public void setPaymentOrigin(Map<String, String> paymentOrigin) {
    this.paymentOrigin = paymentOrigin;
  }

  public void addPaymentOrigin(String key, String value) {
    this.paymentOrigin.put(key, value);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    PaymentTransactionResource paymentTransaction = (PaymentTransactionResource) o;
    return Objects.equals(this.transactionId, paymentTransaction.transactionId) &&
        Objects.equals(this.paymentType, paymentTransaction.paymentType) &&
        Objects.equals(this.customerIdentity, paymentTransaction.customerIdentity) &&
        Objects.equals(this.agentId, paymentTransaction.agentId) &&
        Objects.equals(this.orderNumber, paymentTransaction.orderNumber) &&
        Objects.equals(this.effectiveDate, paymentTransaction.effectiveDate) &&
        Objects.equals(this.channel, paymentTransaction.channel) &&
        Objects.equals(this.channelTransactionId, paymentTransaction.channelTransactionId) &&
        Objects.equals(this.billerMemo, paymentTransaction.billerMemo) &&
        Objects.equals(this.providerRefTransId, paymentTransaction.providerRefTransId) &&
        Objects.equals(this.receiptTimestamp, paymentTransaction.receiptTimestamp) &&
        Objects.equals(this.processedTimestamp, paymentTransaction.processedTimestamp) &&
        Objects.equals(this.persisted, paymentTransaction.persisted) &&
        Objects.equals(this.status, paymentTransaction.status) &&
        Objects.equals(this.authCode, paymentTransaction.authCode) &&
        Objects.equals(this.maskedAccountNumber, paymentTransaction.maskedAccountNumber) &&
        Objects.equals(this.refunds, paymentTransaction.refunds) &&
        Objects.equals(this.returnResource, paymentTransaction.returnResource) &&
        Objects.equals(this.chargebacks, paymentTransaction.chargebacks) &&
        Objects.equals(this.misappliedPayments, paymentTransaction.misappliedPayments) &&
            Objects.equals(this.paymentOrigin, paymentTransaction.paymentOrigin)  ;
  }

  @Override
  public int hashCode() {
    return Objects.hash(transactionId, paymentType, customerIdentity, agentId, orderNumber, effectiveDate, channel, channelTransactionId, billerMemo, providerRefTransId, receiptTimestamp, processedTimestamp, persisted, status, authCode, maskedAccountNumber, refunds, returnResource, chargebacks, misappliedPayments, paymentOrigin);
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

  public List<ChargebackRecordResource> getChargebacks() {
    return chargebacks;
  }

  public void setChargebacks(List<ChargebackRecordResource> chargebacks) {
    this.chargebacks = chargebacks;
  }

  public List<RefundRequestResource> getRefunds() {
    return refunds;
  }

  public void setRefunds(List<RefundRequestResource> refunds) {
    this.refunds = refunds;
  }

  public ReturnRecordResource getReturnResource() {
    return returnResource;
  }

  public void setReturns(ReturnRecordResource returnResource) {
    this.returnResource = returnResource;
  }

  public List<MisappliedPaymentRequestResource> getMisappliedPayments() {
    return misappliedPayments;
  }

  public void setMisappliedPayments(List<MisappliedPaymentRequestResource> misappliedPayments) {
    this.misappliedPayments = misappliedPayments;
  }
}
