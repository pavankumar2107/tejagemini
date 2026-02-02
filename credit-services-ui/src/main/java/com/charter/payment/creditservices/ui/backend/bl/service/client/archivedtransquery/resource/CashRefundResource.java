package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * CashRefund
 */
@Validated
public class CashRefundResource extends PaymentTransactionResource {
  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("originalTransaction")
  private PaymentTransactionResource originalTransaction = null;

  @JsonProperty("reasonCode")
  private String reasonCode = null;

  @JsonProperty("note")
  private String note = null;

  @JsonProperty("sendToAddress")
  private AddressResource sendToAddress = null;

  @JsonProperty("refundMethod")
  private CashRefundMethodResource refundMethod = null;

  @JsonProperty("issueDate")
  private LocalDate issueDate = null;

  @JsonProperty("approver")
  private String approver = null;

  @JsonProperty("result")
  private CashRefundResultResource result = null;

  public CashRefundResource amount(BigDecimal amount) {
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

  public CashRefundResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public CashRefundResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
    if (this.paymentAllocations == null) {
      this.paymentAllocations = new ArrayList<PaymentAllocationResource>();
    }
    this.paymentAllocations.add(paymentAllocationsItem);
    return this;
  }

  /**
   * Get paymentAllocations
   * @return paymentAllocations
  **/
  @Valid
  public List<PaymentAllocationResource> getPaymentAllocations() {
    return paymentAllocations;
  }

  public void setPaymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
  }

  public CashRefundResource originalTransaction(PaymentTransactionResource originalTransaction) {
    this.originalTransaction = originalTransaction;
    return this;
  }

  /**
   * Get originalTransaction
   * @return originalTransaction
  **/

  @Valid
  public PaymentTransactionResource getOriginalTransaction() {
    return originalTransaction;
  }

  public void setOriginalTransaction(PaymentTransactionResource originalTransaction) {
    this.originalTransaction = originalTransaction;
  }

  public CashRefundResource reasonCode(String reasonCode) {
    this.reasonCode = reasonCode;
    return this;
  }

  /**
   * Get reasonCode
   * @return reasonCode
  **/

  public String getReasonCode() {
    return reasonCode;
  }

  public void setReasonCode(String reasonCode) {
    this.reasonCode = reasonCode;
  }

  public CashRefundResource note(String note) {
    this.note = note;
    return this;
  }

  /**
   * Get note
   * @return note
  **/

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }

  public CashRefundResource sendToAddress(AddressResource sendToAddress) {
    this.sendToAddress = sendToAddress;
    return this;
  }

  /**
   * Get sendToAddress
   * @return sendToAddress
  **/

  @Valid
  public AddressResource getSendToAddress() {
    return sendToAddress;
  }

  public void setSendToAddress(AddressResource sendToAddress) {
    this.sendToAddress = sendToAddress;
  }

  public CashRefundResource refundMethod(CashRefundMethodResource refundMethod) {
    this.refundMethod = refundMethod;
    return this;
  }

  /**
   * Get refundMethod
   * @return refundMethod
  **/

  @Valid
  public CashRefundMethodResource getRefundMethod() {
    return refundMethod;
  }

  public void setRefundMethod(CashRefundMethodResource refundMethod) {
    this.refundMethod = refundMethod;
  }

  public CashRefundResource issueDate(LocalDate issueDate) {
    this.issueDate = issueDate;
    return this;
  }

  /**
   * Get issueDate
   * @return issueDate
  **/

  @Valid
  public LocalDate getIssueDate() {
    return issueDate;
  }

  public void setIssueDate(LocalDate issueDate) {
    this.issueDate = issueDate;
  }

  public CashRefundResource approver(String approver) {
    this.approver = approver;
    return this;
  }

  /**
   * Get approver
   * @return approver
  **/

  public String getApprover() {
    return approver;
  }

  public void setApprover(String approver) {
    this.approver = approver;
  }

  public CashRefundResource result(CashRefundResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public CashRefundResultResource getResult() {
    return result;
  }

  public void setResult(CashRefundResultResource result) {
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
    CashRefundResource cashRefund = (CashRefundResource) o;
    return Objects.equals(this.amount, cashRefund.amount) &&
        Objects.equals(this.paymentAllocations, cashRefund.paymentAllocations) &&
        Objects.equals(this.originalTransaction, cashRefund.originalTransaction) &&
        Objects.equals(this.reasonCode, cashRefund.reasonCode) &&
        Objects.equals(this.note, cashRefund.note) &&
        Objects.equals(this.sendToAddress, cashRefund.sendToAddress) &&
        Objects.equals(this.refundMethod, cashRefund.refundMethod) &&
        Objects.equals(this.issueDate, cashRefund.issueDate) &&
        Objects.equals(this.approver, cashRefund.approver) &&
        Objects.equals(this.result, cashRefund.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(amount, paymentAllocations, originalTransaction, reasonCode, note, sendToAddress, refundMethod, issueDate, approver, result, super.hashCode());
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
