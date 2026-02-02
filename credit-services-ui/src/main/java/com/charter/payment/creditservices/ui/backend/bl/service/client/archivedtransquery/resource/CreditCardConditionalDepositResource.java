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
 * CreditCardConditionalDeposit
 */
@Validated
public class CreditCardConditionalDepositResource extends PaymentTransactionResource implements PaymentTransactionDepositResource {
  @JsonProperty("oneTimeFlag")
  private Boolean oneTimeFlag = null;

  @JsonProperty("paymentMethod")
  private CreditCardPaymentMethodResource paymentMethod = null;

  @JsonProperty("providerName")
  private String providerName = null;

  @JsonProperty("amount")
  private BigDecimal amount = null;

  @JsonProperty("paymentAllocations")
  @Valid
  private List<PaymentAllocationResource> paymentAllocations = null;

  @JsonProperty("CITMITMessageType")
  private CITMITMessageTypeResource CITMITMessageType = null;

  @JsonProperty("CITRefId")
  private String CITRefId = null;

  @JsonProperty("levelTwoData")
  private LevelTwoDataResource levelTwoData = null;

  @JsonProperty("levelThreeData")
  private LevelThreeDataResource levelThreeData = null;

  @JsonProperty("discLineItemData")
  private DiscoverLineItemLevelDataResource discLineItemData = null;

  @JsonProperty("result")
  private CreditCardConditionalDepositResultResource result = null;

  public CreditCardConditionalDepositResource oneTimeFlag(Boolean oneTimeFlag) {
    this.oneTimeFlag = oneTimeFlag;
    return this;
  }

  /**
   * Get oneTimeFlag
   * @return oneTimeFlag
  **/

  public Boolean isOneTimeFlag() {
    return oneTimeFlag;
  }

  public void setOneTimeFlag(Boolean oneTimeFlag) {
    this.oneTimeFlag = oneTimeFlag;
  }

  public CreditCardConditionalDepositResource paymentMethod(CreditCardPaymentMethodResource paymentMethod) {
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

  public CreditCardConditionalDepositResource providerName(String providerName) {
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

  public CreditCardConditionalDepositResource amount(BigDecimal amount) {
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

  public CreditCardConditionalDepositResource paymentAllocations(List<PaymentAllocationResource> paymentAllocations) {
    this.paymentAllocations = paymentAllocations;
    return this;
  }

  public CreditCardConditionalDepositResource addPaymentAllocationsItem(PaymentAllocationResource paymentAllocationsItem) {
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

  public CreditCardConditionalDepositResource CITMITMessageType(CITMITMessageTypeResource CITMITMessageType) {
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

  public CreditCardConditionalDepositResource CITRefId(String CITRefId) {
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

  public CreditCardConditionalDepositResource levelTwoData(LevelTwoDataResource levelTwoData) {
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

  public CreditCardConditionalDepositResource levelThreeData(LevelThreeDataResource levelThreeData) {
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

  public CreditCardConditionalDepositResource discoverLineItemData(DiscoverLineItemLevelDataResource discoverLineItemLevelData) {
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

  public CreditCardConditionalDepositResource result(CreditCardConditionalDepositResultResource result) {
    this.result = result;
    return this;
  }

  /**
   * Get result
   * @return result
  **/

  @Valid
  public CreditCardConditionalDepositResultResource getResult() {
    return result;
  }

  public void setResult(CreditCardConditionalDepositResultResource result) {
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
    CreditCardConditionalDepositResource creditCardConditionalDeposit = (CreditCardConditionalDepositResource) o;
    return Objects.equals(this.oneTimeFlag, creditCardConditionalDeposit.oneTimeFlag) &&
        Objects.equals(this.paymentMethod, creditCardConditionalDeposit.paymentMethod) &&
        Objects.equals(this.providerName, creditCardConditionalDeposit.providerName) &&
        Objects.equals(this.amount, creditCardConditionalDeposit.amount) &&
        Objects.equals(this.paymentAllocations, creditCardConditionalDeposit.paymentAllocations) &&
        Objects.equals(this.CITMITMessageType, creditCardConditionalDeposit.CITMITMessageType) &&
        Objects.equals(this.CITRefId, creditCardConditionalDeposit.CITRefId) &&
        Objects.equals(this.levelTwoData, creditCardConditionalDeposit.levelTwoData) &&
        Objects.equals(this.levelThreeData, creditCardConditionalDeposit.levelThreeData) &&
        Objects.equals(this.discLineItemData, creditCardConditionalDeposit.discLineItemData) &&
        Objects.equals(this.result, creditCardConditionalDeposit.result) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(oneTimeFlag, paymentMethod, providerName, amount, paymentAllocations, CITMITMessageType, CITRefId, levelTwoData, levelThreeData, discLineItemData, result, super.hashCode());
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
