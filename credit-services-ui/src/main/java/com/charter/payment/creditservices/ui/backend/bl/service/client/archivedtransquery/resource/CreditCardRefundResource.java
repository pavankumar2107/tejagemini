package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * CreditCardRefund
 */
@Validated
public class CreditCardRefundResource extends PaymentTransactionResource {
  @JsonProperty("providerName")
  private String providerName = null;

  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("originalDepositTransaction")
  private PaymentTransactionResource originalDepositTransaction = null;

  @JsonProperty("refundAuthTransaction")
  private CreditCardAuthorizationResource refundAuthTransaction = null;

  @JsonProperty("result")
  private CreditCardRefundResultResource result = null;

  public CreditCardRefundResource providerName(String providerName) {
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

  public CreditCardRefundResource amount(BigDecimal amount) {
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

  public CreditCardRefundResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public CreditCardRefundResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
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

  public CreditCardRefundResource originalDepositTransaction(PaymentTransactionResource originalDepositTransaction) {
    this.originalDepositTransaction = originalDepositTransaction;
    return this;
  }

  /**
   * Get originalDepositTransaction
   * @return originalDepositTransaction
  **/

  @Valid
  public PaymentTransactionResource getOriginalDepositTransaction() {
    return originalDepositTransaction;
  }

  public void setOriginalDepositTransaction(PaymentTransactionResource originalDepositTransaction) {
    this.originalDepositTransaction = originalDepositTransaction;
  }

  public CreditCardRefundResource refundAuthTransaction(CreditCardAuthorizationResource refundAuthTransaction) {
    this.refundAuthTransaction = refundAuthTransaction;
    return this;
  }

  /**
   * Get refundAuthTransaction
   * @return refundAuthTransaction
  **/

  @Valid
  public CreditCardAuthorizationResource getRefundAuthTransaction() {
    return refundAuthTransaction;
  }

  public void setRefundAuthTransaction(CreditCardAuthorizationResource refundAuthTransaction) {
    this.refundAuthTransaction = refundAuthTransaction;
  }

  public CreditCardRefundResource result(CreditCardRefundResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public CreditCardRefundResultResource getResult() {
    return result;
  }

  public void setResult(CreditCardRefundResultResource result) {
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
    CreditCardRefundResource creditCardRefund = (CreditCardRefundResource) o;
    return Objects.equals(this.providerName, creditCardRefund.providerName) &&
        Objects.equals(this.amount, creditCardRefund.amount) &&
        Objects.equals(this.paymentAllocations, creditCardRefund.paymentAllocations) &&
        Objects.equals(this.originalDepositTransaction, creditCardRefund.originalDepositTransaction) &&
        Objects.equals(this.refundAuthTransaction, creditCardRefund.refundAuthTransaction) &&
        Objects.equals(this.result, creditCardRefund.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(providerName, amount, paymentAllocations, originalDepositTransaction, refundAuthTransaction, result, super.hashCode());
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
