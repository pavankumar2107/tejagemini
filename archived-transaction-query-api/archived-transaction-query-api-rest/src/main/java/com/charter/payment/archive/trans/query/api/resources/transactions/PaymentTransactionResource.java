package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.controller.ArchivedTransactionQueryController;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ChargebackRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.MisappliedPaymentRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.RefundRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ReturnRecordResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import jakarta.persistence.Column;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * PaymentTransaction
 */
@Validated
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "transactionType", visible = true )
@JsonSubTypes({
  @JsonSubTypes.Type(value = CreditCardAuthorizationResource.class, name = "CreditCardAuthorization"),
  @JsonSubTypes.Type(value = CreditCardAuthorizationReversalResource.class, name = "CreditCardAuthorizationReversal"),
  @JsonSubTypes.Type(value = EFTValidationResource.class, name = "EFTValidation"),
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
@ToString
public abstract class PaymentTransactionResource implements Comparable<PaymentTransactionResource>{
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

  @JsonProperty("status")
  private PaymentTransactionStatusResource status = null;

  @JsonProperty("authCode")
  private String authCode = null;

  @JsonProperty("maskedAccountNumber")
  private String maskedAccountNumber = null;

  List<ChargebackRecordResource> chargebacks;

  List<RefundRequestResource> refunds;

  ReturnRecordResource returnResource;

  List<MisappliedPaymentRequestResource> misappliedPayments;

  boolean refundsPresent;
  boolean returnPresent;
  boolean chargebacksPresent;
  boolean misappliedPresent;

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

  public boolean getRefundsPresent() {
    return refundsPresent;
  }

  public void setRefundsPresent(boolean refundsPresent) {
    this.refundsPresent = refundsPresent;
  }

  public boolean getReturnPresent() {
    return returnPresent;
  }

  public void setReturnPresent(boolean returnPresent) {
    this.returnPresent = returnPresent;
  }

  public boolean getChargebacksPresent() {
    return chargebacksPresent;
  }

  public void setChargebacksPresent(boolean chargebacksPresent) {
    this.chargebacksPresent = chargebacksPresent;
  }

  public boolean getMisappliedPresent() {
    return misappliedPresent;
  }

  public void setMisappliedPresent(boolean misappliedPresent) {
    this.misappliedPresent = misappliedPresent;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    PaymentTransactionResource that = (PaymentTransactionResource) o;
    return Objects.equals(transactionId, that.transactionId) &&
            paymentType == that.paymentType &&
            Objects.equals(customerIdentity, that.customerIdentity) &&
            Objects.equals(agentId, that.agentId) &&
            Objects.equals(orderNumber, that.orderNumber) &&
            Objects.equals(effectiveDate, that.effectiveDate) &&
            Objects.equals(channel, that.channel) &&
            Objects.equals(channelTransactionId, that.channelTransactionId) &&
            Objects.equals(billerMemo, that.billerMemo) &&
            Objects.equals(providerRefTransId, that.providerRefTransId) &&
            Objects.equals(entryTimestamp, that.entryTimestamp) &&
            Objects.equals(receiptTimestamp, that.receiptTimestamp) &&
            Objects.equals(processedTimestamp, that.processedTimestamp) &&
            status == that.status &&
            Objects.equals(authCode, that.authCode) &&
            Objects.equals(maskedAccountNumber, that.maskedAccountNumber) &&
            Objects.equals(chargebacks, that.chargebacks) &&
            Objects.equals(refunds, that.refunds) &&
            Objects.equals(returnResource, that.returnResource) &&
            Objects.equals(misappliedPayments, that.misappliedPayments) &&
            Objects.equals(refundsPresent, that.refundsPresent) &&
            Objects.equals(returnPresent, that.returnPresent)&&
            Objects.equals(misappliedPresent, that.misappliedPresent)&&
            Objects.equals(chargebacksPresent, that.chargebacksPresent);
  }

  @Override
  public int hashCode() {
    return Objects.hash(transactionId, paymentType, customerIdentity, agentId, orderNumber, effectiveDate, channel, channelTransactionId, billerMemo, providerRefTransId, entryTimestamp, receiptTimestamp, processedTimestamp, status, authCode, maskedAccountNumber, chargebacks, refunds, returnResource, misappliedPayments, returnPresent, misappliedPresent, refundsPresent, chargebacksPresent);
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

  public List<RefundRequestResource> getRefunds() {
    return refunds;
  }

  public void setRefunds(List<RefundRequestResource> refunds) {
    this.refunds = refunds;
  }

  public List<ChargebackRecordResource> getChargebacks() {
    return chargebacks;
  }

  public void setChargebacks(List<ChargebackRecordResource> chargebacks) {
    this.chargebacks = chargebacks;
  }

  public ReturnRecordResource getReturnResource() {
    return returnResource;
  }

  public void setReturnResource(ReturnRecordResource returnResource) {
    this.returnResource = returnResource;
  }

  public List<MisappliedPaymentRequestResource> getMisappliedPayments() {
    return misappliedPayments;
  }

  public void setMisappliedPayments(List<MisappliedPaymentRequestResource> misappliedPayments) {
    this.misappliedPayments = misappliedPayments;
  }

  @Override
  public int compareTo(PaymentTransactionResource p) {
    if(this.getProcessedTimestamp() == null){
      if(p.getProcessedTimestamp() == null){
        return 0;
      }
      return -1;
    }
    if(p.getProcessedTimestamp() == null)
    {
      return 1;
    }
    return this.getProcessedTimestamp().compareTo(p.getProcessedTimestamp());
  }
}
