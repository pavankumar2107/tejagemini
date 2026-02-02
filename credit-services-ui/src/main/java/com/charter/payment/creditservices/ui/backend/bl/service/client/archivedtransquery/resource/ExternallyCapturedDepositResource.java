package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * ExternallyCapturedDeposit
 */
@Validated
public class ExternallyCapturedDepositResource extends PaymentTransactionResource {
  @JsonProperty("extSystemId")
  private String extSystemId = null;

  @JsonProperty("extReferenceId")
  private String extReferenceId = null;

  @JsonProperty("extReferenceTimestamp")
  private Instant extReferenceTimestamp = null;

  @JsonProperty("extEntryTimestamp")
  private Instant extEntryTimestamp = null;

  @JsonProperty("storeId")
  private String storeId = null;

  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("depositType")
  private ExternalDepositTypeResource depositType = null;

  @JsonProperty("accountLastFour")
  private String accountLastFour = null;

  @JsonProperty("drawer")
  private String drawer = null;

  @JsonProperty("ccType")
  private CreditCardTypeResource ccType = null;

  @JsonProperty("result")
  private ExternallyCapturedDepositResultResource result = null;

  public ExternallyCapturedDepositResource extSystemId(String extSystemId) {
    this.extSystemId = extSystemId;
    return this;
  }

  /**
   * Get extSystemId
   * @return extSystemId
  **/

  public String getExtSystemId() {
    return extSystemId;
  }

  public void setExtSystemId(String extSystemId) {
    this.extSystemId = extSystemId;
  }

  public ExternallyCapturedDepositResource extReferenceId(String extReferenceId) {
    this.extReferenceId = extReferenceId;
    return this;
  }

  /**
   * Get extReferenceId
   * @return extReferenceId
  **/

  public String getExtReferenceId() {
    return extReferenceId;
  }

  public void setExtReferenceId(String extReferenceId) {
    this.extReferenceId = extReferenceId;
  }

  public ExternallyCapturedDepositResource extReferenceTimestamp(Instant extReferenceTimestamp) {
    this.extReferenceTimestamp = extReferenceTimestamp;
    return this;
  }

  /**
   * Get extReferenceTimestamp
   * @return extReferenceTimestamp
  **/

  @Valid
  public Instant getExtReferenceTimestamp() {
    return extReferenceTimestamp;
  }

  public void setExtReferenceTimestamp(Instant extReferenceTimestamp) {
    this.extReferenceTimestamp = extReferenceTimestamp;
  }

  public ExternallyCapturedDepositResource extEntryTimestamp(Instant extEntryTimestamp) {
    this.extEntryTimestamp = extEntryTimestamp;
    return this;
  }

  /**
   * Get extEntryTimestamp
   * @return extEntryTimestamp
  **/

  @Valid
  public Instant getExtEntryTimestamp() {
    return extEntryTimestamp;
  }

  public void setExtEntryTimestamp(Instant extEntryTimestamp) {
    this.extEntryTimestamp = extEntryTimestamp;
  }

  public ExternallyCapturedDepositResource storeId(String storeId) {
    this.storeId = storeId;
    return this;
  }

  /**
   * Get storeId
   * @return storeId
  **/

  public String getStoreId() {
    return storeId;
  }

  public void setStoreId(String storeId) {
    this.storeId = storeId;
  }

  public ExternallyCapturedDepositResource amount(BigDecimal amount) {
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

  public ExternallyCapturedDepositResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public ExternallyCapturedDepositResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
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

  public ExternallyCapturedDepositResource depositType(ExternalDepositTypeResource depositType) {
    this.depositType = depositType;
    return this;
  }

  /**
   * Get depositType
   * @return depositType
  **/

  @Valid
  public ExternalDepositTypeResource getDepositType() {
    return depositType;
  }

  public void setDepositType(ExternalDepositTypeResource depositType) {
    this.depositType = depositType;
  }

  public ExternallyCapturedDepositResource accountLastFour(String accountLastFour) {
    this.accountLastFour = accountLastFour;
    return this;
  }

  /**
   * Last 4 digits of EFT account or card number
   * @return accountLastFour
  **/

  public String getAccountLastFour() {
    return accountLastFour;
  }

  public void setAccountLastFour(String accountLastFour) {
    this.accountLastFour = accountLastFour;
  }

  public ExternallyCapturedDepositResource cashDrawer(String cashDrawer) {
    this.drawer = cashDrawer;
    return this;
  }

  /**
   * Cash drawer that received the payment. Only for CASH deposit types.
   * @return drawer
  **/

  public String getDrawer() {
    return drawer;
  }

  public void setDrawer(String drawer) {
    this.drawer = drawer;
  }

  public ExternallyCapturedDepositResource ccType(CreditCardTypeResource ccType) {
    this.ccType = ccType;
    return this;
  }

  /**
   * Get ccType
   * @return ccType
  **/

  @Valid
  public CreditCardTypeResource getCcType() {
    return ccType;
  }

  public void setCcType(CreditCardTypeResource ccType) {
    this.ccType = ccType;
  }

  public ExternallyCapturedDepositResource result(ExternallyCapturedDepositResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
   **/

  @Valid
  public ExternallyCapturedDepositResultResource getResult() {
    return result;
  }

  public void setResult(ExternallyCapturedDepositResultResource result) {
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
    ExternallyCapturedDepositResource externallyCapturedDeposit = (ExternallyCapturedDepositResource) o;
    return Objects.equals(this.extSystemId, externallyCapturedDeposit.extSystemId) &&
        Objects.equals(this.extReferenceId, externallyCapturedDeposit.extReferenceId) &&
        Objects.equals(this.extReferenceTimestamp, externallyCapturedDeposit.extReferenceTimestamp) &&
        Objects.equals(this.extEntryTimestamp, externallyCapturedDeposit.extEntryTimestamp) &&
        Objects.equals(this.storeId, externallyCapturedDeposit.storeId) &&
        Objects.equals(this.amount, externallyCapturedDeposit.amount) &&
        Objects.equals(this.paymentAllocations, externallyCapturedDeposit.paymentAllocations) &&
        Objects.equals(this.depositType, externallyCapturedDeposit.depositType) &&
        Objects.equals(this.accountLastFour, externallyCapturedDeposit.accountLastFour) &&
        Objects.equals(this.drawer, externallyCapturedDeposit.drawer) &&
        Objects.equals(this.ccType, externallyCapturedDeposit.ccType) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(extSystemId, extReferenceId, extReferenceTimestamp, extEntryTimestamp, storeId, amount, paymentAllocations, depositType, accountLastFour, drawer, ccType, super.hashCode());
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
