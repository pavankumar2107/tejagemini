package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * CashDeposit
 */
@Validated
public class CashDepositResource extends PaymentTransactionResource {
  @JsonProperty("drawerId")
  private String drawerId = null;

  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("result")
  private CashDepositResultResource result = null;

  public CashDepositResource drawerId(String drawerId) {
    this.drawerId = drawerId;
    return this;
  }

  /**
   * Get drawerId
   * @return drawerId
  **/

  public String getDrawerId() {
    return drawerId;
  }

  public void setDrawerId(String drawerId) {
    this.drawerId = drawerId;
  }

  public CashDepositResource amount(BigDecimal amount) {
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

  public CashDepositResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public CashDepositResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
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

  public CashDepositResource result(CashDepositResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public CashDepositResultResource getResult() {
    return result;
  }

  public void setResult(CashDepositResultResource result) {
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
    CashDepositResource cashDeposit = (CashDepositResource) o;
    return Objects.equals(this.drawerId, cashDeposit.drawerId) &&
        Objects.equals(this.amount, cashDeposit.amount) &&
        Objects.equals(this.paymentAllocations, cashDeposit.paymentAllocations) &&
        Objects.equals(this.result, cashDeposit.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(drawerId, amount, paymentAllocations, result, super.hashCode());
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
