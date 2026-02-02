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
 * EFTConditionalDeposit
 */
@Validated
@ToString
public class EFTConditionalDepositResource extends ArchivedPaymentTransactionResource implements PaymentTransactionDepositResource {
  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("paymentMethod")
  private EFTPaymentMethodResource paymentMethod = null;

  @JsonProperty("providerName")
  private String providerName = null;

  @JsonProperty("billingAddress")
  private AddressResource billingAddress = null;

  @JsonProperty("result")
  private EFTConditionalDepositResultResource result = null;

  public EFTConditionalDepositResource amount(BigDecimal amount) {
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

  public EFTConditionalDepositResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public EFTConditionalDepositResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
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

  public EFTConditionalDepositResource paymentMethod(EFTPaymentMethodResource paymentMethod) {
    this.paymentMethod = paymentMethod;
    return this;
  }

  /**
   * Get paymentMethod
   * @return paymentMethod
  **/

  @Valid
  public EFTPaymentMethodResource getPaymentMethod() {
    return paymentMethod;
  }

  public void setPaymentMethod(EFTPaymentMethodResource paymentMethod) {
    this.paymentMethod = paymentMethod;
  }

  public EFTConditionalDepositResource providerName(String providerName) {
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

  public EFTConditionalDepositResource billingAddress(AddressResource billingAddress) {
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

  public EFTConditionalDepositResource result(EFTConditionalDepositResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public EFTConditionalDepositResultResource getResult() {
    return result;
  }

  public void setResult(EFTConditionalDepositResultResource result) {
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
    EFTConditionalDepositResource efTConditionalDeposit = (EFTConditionalDepositResource) o;
    return Objects.equals(this.amount, efTConditionalDeposit.amount) &&
        Objects.equals(this.paymentAllocations, efTConditionalDeposit.paymentAllocations) &&
        Objects.equals(this.paymentMethod, efTConditionalDeposit.paymentMethod) &&
        Objects.equals(this.providerName, efTConditionalDeposit.providerName) &&
        Objects.equals(this.billingAddress, efTConditionalDeposit.billingAddress) &&
        Objects.equals(this.result, efTConditionalDeposit.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(amount, paymentAllocations, paymentMethod, providerName, billingAddress, result, super.hashCode());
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
