package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * CreditCardDeposit
 */
@Validated
@ToString
public class CreditCardDepositResource extends ArchivedPaymentTransactionResource implements PaymentTransactionDepositResource {
  @JsonProperty("creditCardAuthTransaction")
  private CreditCardAuthorizationResource creditCardAuthTransaction = null;

  @JsonProperty("authResponseDate")
  private LocalDate authResponseDate = null;

  @JsonProperty("CITMITMessageType")
  private CITMITMessageTypeResource CITMITMessageType = null;

  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("CITRefId")
  private String CITRefId = null;

  @JsonProperty("agentAssist")
  private boolean agentAssist = false;

  @JsonProperty("levelTwoData")
  private LevelTwoDataResource levelTwoData = null;

  @JsonProperty("levelThreeData")
  private LevelThreeDataResource levelThreeData = null;

  @JsonProperty("discLineItemData")
  private DiscoverLineItemLevelDataResource discLineItemData = null;

  @JsonProperty("result")
  private CreditCardDepositResultResource result = null;
  @JsonProperty("paymentOrigin")
  private Map<String, String> paymentOrigin = new HashMap();

  public CreditCardDepositResource creditCardAuthTransaction(CreditCardAuthorizationResource creditCardAuthTransaction) {
    this.creditCardAuthTransaction = creditCardAuthTransaction;
    return this;
  }

  /**
   * Get creditCardAuthTransaction
   * @return creditCardAuthTransaction
  **/

  @Valid
  public CreditCardAuthorizationResource getCreditCardAuthTransaction() {
    return creditCardAuthTransaction;
  }

  public void setCreditCardAuthTransaction(CreditCardAuthorizationResource creditCardAuthTransaction) {
    this.creditCardAuthTransaction = creditCardAuthTransaction;
  }

  public CreditCardDepositResource authResponseDate(LocalDate authResponseDate) {
    this.authResponseDate = authResponseDate;
    return this;
  }

  /**
   * Get authResponseDate
   * @return authResponseDate
  **/

  @Valid
  public LocalDate getAuthResponseDate() {
    return authResponseDate;
  }

  public void setAuthResponseDate(LocalDate authResponseDate) {
    this.authResponseDate = authResponseDate;
  }

  public CreditCardDepositResource CITMITMessageType(CITMITMessageTypeResource CITMITMessageType) {
    this.CITMITMessageType = CITMITMessageType;
    return this;
  }

  /**
   * Get CITMITMessageType
   * @return CITMITMessageType
  **/

  @Valid
  public CITMITMessageTypeResource getCITMITMessageType() {
    return CITMITMessageType;
  }

  public void setCITMITMessageType(CITMITMessageTypeResource CITMITMessageType) {
    this.CITMITMessageType = CITMITMessageType;
  }

  public CreditCardDepositResource amount(BigDecimal amount) {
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

  public CreditCardDepositResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public CreditCardDepositResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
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

  public CreditCardDepositResource CITRefId(String CITRefId) {
    this.CITRefId = CITRefId;
    return this;
  }

  /**
   * Get CITRefId
   * @return CITRefId
  **/

  public String getCITRefId() {
    return CITRefId;
  }

  public void setCITRefId(String CITRefId) {
    this.CITRefId = CITRefId;
  }

  public CreditCardDepositResource agentAssist(boolean agentAssist) {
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

  public CreditCardDepositResource levelTwoData(LevelTwoDataResource levelTwoData) {
    this.levelTwoData = levelTwoData;
    return this;
  }

  /**
   * Get levelTwoData
   * @return levelTwoData
  **/

  @Valid
  public LevelTwoDataResource getLevelTwoData() {
    return levelTwoData;
  }

  public void setLevelTwoData(LevelTwoDataResource levelTwoData) {
    this.levelTwoData = levelTwoData;
  }

  public CreditCardDepositResource levelThreeData(LevelThreeDataResource levelThreeData) {
    this.levelThreeData = levelThreeData;
    return this;
  }

  /**
   * Get levelThreeData
   * @return levelThreeData
  **/

  @Valid
  public LevelThreeDataResource getLevelThreeData() {
    return levelThreeData;
  }

  public void setLevelThreeData(LevelThreeDataResource levelThreeData) {
    this.levelThreeData = levelThreeData;
  }

  public CreditCardDepositResource discoverLineItemData(DiscoverLineItemLevelDataResource discoverLineItemLevelData) {
    this.discLineItemData = discoverLineItemLevelData;
    return this;
  }

  /**
   * Get discLineItemData
   * @return discLineItemData
  **/

  @Valid
  public DiscoverLineItemLevelDataResource getDiscLineItemData() {
    return discLineItemData;
  }

  public void setDiscLineItemData(DiscoverLineItemLevelDataResource discLineItemData) {
    this.discLineItemData = discLineItemData;
  }

  public CreditCardDepositResource result(CreditCardDepositResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public CreditCardDepositResultResource getResult() {
    return result;
  }

  public void setResult(CreditCardDepositResultResource result) {
    this.result = result;
  }

  public CreditCardDepositResource paymentOrigin(Map<String, String> paymentOrigin) {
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
    CreditCardDepositResource creditCardDeposit = (CreditCardDepositResource) o;
    return Objects.equals(this.creditCardAuthTransaction, creditCardDeposit.creditCardAuthTransaction) &&
        Objects.equals(this.authResponseDate, creditCardDeposit.authResponseDate) &&
        Objects.equals(this.CITMITMessageType, creditCardDeposit.CITMITMessageType) &&
        Objects.equals(this.amount, creditCardDeposit.amount) &&
        Objects.equals(this.paymentAllocations, creditCardDeposit.paymentAllocations) &&
        Objects.equals(this.CITRefId, creditCardDeposit.CITRefId) &&
        Objects.equals(this.agentAssist, creditCardDeposit.agentAssist) &&
        Objects.equals(this.levelTwoData, creditCardDeposit.levelTwoData) &&
        Objects.equals(this.levelThreeData, creditCardDeposit.levelThreeData) &&
        Objects.equals(this.discLineItemData, creditCardDeposit.discLineItemData) &&
        Objects.equals(this.result, creditCardDeposit.result) &&
            Objects.equals(this.paymentOrigin, creditCardDeposit.paymentOrigin) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(creditCardAuthTransaction, authResponseDate, CITMITMessageType, amount, paymentAllocations, CITRefId, agentAssist, levelTwoData, levelThreeData, discLineItemData, result, paymentOrigin, super.hashCode());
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
