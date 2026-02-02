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
 * CreditCardTokenization
 */
@Validated
public class CreditCardTokenizeResource extends PaymentTransactionResource {
  @JsonProperty("paymentMethod")
  private CreditCardPaymentMethodResource paymentMethod = null;

  @JsonProperty("providerName")
  private String providerName = null;

  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("ccCardVendor")
  private CreditCardTypeResource ccCardVendor = null;

  @JsonProperty("result")
  private CreditCardTokenizeResultResource result = null;

  public CreditCardTokenizeResource paymentMethod(CreditCardPaymentMethodResource paymentMethod) {
    this.paymentMethod = paymentMethod;
    return this;
  }

  /**
   * Get paymentMethod
   * @return paymentMethod
  **/

  @Valid
  public CreditCardPaymentMethodResource getPaymentMethod() {
    return paymentMethod;
  }

  public void setPaymentMethod(CreditCardPaymentMethodResource paymentMethod) {
    this.paymentMethod = paymentMethod;
  }

  public CreditCardTokenizeResource providerName(String providerName) {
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

  public CreditCardTokenizeResource amount(BigDecimal amount) {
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

  public CreditCardTokenizeResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public CreditCardTokenizeResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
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

  public CreditCardTokenizeResource CCCardVendor(CreditCardTypeResource ccCardVendor) {
    this.ccCardVendor = ccCardVendor;
    return this;
  }

  /**
   * Get ccCardVendor
   * @return ccCardVendor
  **/

  @Valid
  public CreditCardTypeResource getCCCardVendor() {
    return ccCardVendor;
  }

  public void setCCCardVendor(CreditCardTypeResource ccCardVendor) {
    this.ccCardVendor = ccCardVendor;
  }

  public CreditCardTokenizeResource result(CreditCardTokenizeResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public CreditCardTokenizeResultResource getResult() {
    return result;
  }

  public void setResult(CreditCardTokenizeResultResource result) {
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
    CreditCardTokenizeResource creditCardTokenization = (CreditCardTokenizeResource) o;
    return Objects.equals(this.paymentMethod, creditCardTokenization.paymentMethod) &&
        Objects.equals(this.providerName, creditCardTokenization.providerName) &&
        Objects.equals(this.amount, creditCardTokenization.amount) &&
        Objects.equals(this.paymentAllocations, creditCardTokenization.paymentAllocations) &&
        Objects.equals(this.ccCardVendor, creditCardTokenization.ccCardVendor) &&
        Objects.equals(this.result, creditCardTokenization.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(paymentMethod, providerName, amount, paymentAllocations, ccCardVendor, result, super.hashCode());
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
