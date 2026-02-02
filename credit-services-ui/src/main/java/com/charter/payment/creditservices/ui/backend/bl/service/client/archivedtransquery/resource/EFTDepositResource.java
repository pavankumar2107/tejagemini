package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * EFTDeposit
 */
@Validated
public class EFTDepositResource extends PaymentTransactionResource implements PaymentTransactionDepositResource {
  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("eftValidationTxn")
  private CreditCardValidationResource eftValidationTxn = null;

  @JsonProperty("agentAssist")
  private boolean agentAssist = false;

  @JsonProperty("billingAddress")
  private AddressResource billingAddress = null;

  @JsonProperty("result")
  private EFTDepositResultResource result = null;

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

  public EFTDepositResource eftValidationTxn(CreditCardValidationResource eftValidationTxn) {
    this.eftValidationTxn = eftValidationTxn;
    return this;
  }

  /**
   * Get eftValidationTxn
   * @return eftValidationTxn
  **/

  @Valid
  public CreditCardValidationResource getEftValidationTxn() {
    return eftValidationTxn;
  }

  public void setEftValidationTxn(CreditCardValidationResource eftValidationTxn) {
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
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(amount, paymentAllocations, eftValidationTxn, agentAssist, billingAddress, result, super.hashCode());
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
