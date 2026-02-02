package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * EFTRefund
 */
@Validated
@ToString
public class EFTRefundResource extends PaymentTransactionResource {
  @JsonProperty("providerName")
  private String providerName = null;

  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("originalDepositTransaction")
  private PaymentTransactionResource originalDepositTransaction = null;

  @JsonProperty("result")
  private EFTRefundResultResource result = null;

  public EFTRefundResource providerName(String providerName) {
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

  public EFTRefundResource amount(BigDecimal amount) {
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

  public EFTRefundResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public EFTRefundResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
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

  public EFTRefundResource originalDepositTransaction(PaymentTransactionResource originalDepositTransaction) {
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

  public EFTRefundResource result(EFTRefundResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public EFTRefundResultResource getResult() {
    return result;
  }

  public void setResult(EFTRefundResultResource result) {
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
    EFTRefundResource efTRefund = (EFTRefundResource) o;
    return Objects.equals(this.providerName, efTRefund.providerName) &&
        Objects.equals(this.amount, efTRefund.amount) &&
        Objects.equals(this.paymentAllocations, efTRefund.paymentAllocations) &&
        Objects.equals(this.originalDepositTransaction, efTRefund.originalDepositTransaction) &&
        Objects.equals(this.result, efTRefund.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(providerName, amount, paymentAllocations, originalDepositTransaction, result, super.hashCode());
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
