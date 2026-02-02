package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;

/**
 * EFTDeposit
 */
@Validated
@ToString
public class EFTDepositResource extends ArchivedPaymentTransactionResource implements PaymentTransactionDepositResource {
  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("eftValidationTxn")
  private EFTValidationResource eftValidationTxn = null;

  @JsonProperty("agentAssist")
  private boolean agentAssist = false;

  @JsonProperty("billingAddress")
  private AddressResource billingAddress = null;

  @JsonProperty("result")
  private EFTDepositResultResource result = null;
  @JsonProperty("paymentOrigin")
  private Map<String, String> paymentOrigin = new HashMap();
  public EFTDepositResource amount(BigDecimal amount) {
    this.amount = amount;
    return this;
  }

  /**
   * Get amount
   * @return amount
  **/

  public EFTPaymentMethodResource getPaymentMethod() {
    return eftValidationTxn == null ? null : eftValidationTxn.getPaymentMethod();
  }

  @Valid
  public BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  public EFTDepositResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public EFTDepositResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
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

  public EFTDepositResource eftValidationTxn(EFTValidationResource eftValidationTxn) {
    this.eftValidationTxn = eftValidationTxn;
    return this;
  }

  /**
   * Get eftValidationTxn
   * @return eftValidationTxn
  **/

  @Valid
  public EFTValidationResource getEftValidationTxn() {
    return eftValidationTxn;
  }

  public void setEftValidationTxn(EFTValidationResource eftValidationTxn) {
    this.eftValidationTxn = eftValidationTxn;
  }

  public EFTDepositResource agentAssist(boolean agentAssist) {
    this.agentAssist = agentAssist;
    return this;
  }

  /**
   * Get agentAssist
   * @return agentAssist
  **/

  public boolean isAgentAssist() {
    return agentAssist;
  }

  public void setAgentAssist(boolean agentAssist) {
    this.agentAssist = agentAssist;
  }

  public EFTDepositResource billingAddress(AddressResource billingAddress) {
    this.billingAddress = billingAddress;
    return this;
  }

  /**
   * Get billingAddress
   * @return billingAddress
  **/

  @Valid
  public AddressResource getBillingAddress() {
    return billingAddress;
  }

  public void setBillingAddress(AddressResource billingAddress) {
    this.billingAddress = billingAddress;
  }

  public EFTDepositResource result(EFTDepositResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public EFTDepositResultResource getResult() {
    return result;
  }

  public void setResult(EFTDepositResultResource result) {
    this.result = result;
  }

  public EFTDepositResource paymentOrigin(Map<String, String> paymentOrigin) {
    this.paymentOrigin = paymentOrigin;
    return this;
  }

  /**
   * Get paymentOrigin
   * @return paymentOrigin
   **/

  public Map<String, String> getPaymentOrigin() { return paymentOrigin; }

  public void setPaymentOrigin(Map<String, String> paymentOrigin) { this.paymentOrigin = paymentOrigin; }
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EFTDepositResource efTDeposit = (EFTDepositResource) o;
    return Objects.equals(this.amount, efTDeposit.amount) &&
        Objects.equals(this.paymentAllocations, efTDeposit.paymentAllocations) &&
        Objects.equals(this.eftValidationTxn, efTDeposit.eftValidationTxn) &&
        Objects.equals(this.agentAssist, efTDeposit.agentAssist) &&
        Objects.equals(this.billingAddress, efTDeposit.billingAddress) &&
        Objects.equals(this.result, efTDeposit.result) &&
            Objects.equals(this.paymentOrigin, efTDeposit.paymentOrigin) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(amount, paymentAllocations, eftValidationTxn, agentAssist, billingAddress, result, paymentOrigin, super.hashCode());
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
