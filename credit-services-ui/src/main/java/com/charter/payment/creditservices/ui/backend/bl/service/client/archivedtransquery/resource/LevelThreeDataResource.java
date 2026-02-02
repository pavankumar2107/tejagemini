package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.AddressResource;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * LevelThreeData
 */
@Validated
public class LevelThreeDataResource {
  @JsonProperty("freightAmount")
  private String freightAmount = null;

  @JsonProperty("dutyAmount")
  private String dutyAmount = null;

  @JsonProperty("discountApplied")
  private String discountApplied = null;

  @JsonProperty("description")
  private String description = null;

  @JsonProperty("productCode")
  private String productCode = null;

  @JsonProperty("quantity")
  private String quantity = null;

  @JsonProperty("unitOfMeasure")
  private String unitOfMeasure = null;

  @JsonProperty("lineItemTotal")
  private String lineItemTotal = null;

  @JsonProperty("discountAmount")
  private String discountAmount = null;

  @JsonProperty("itemCommodityCode")
  private String itemCommodityCode = null;

  @JsonProperty("unitCost")
  private String unitCost = null;

  @JsonProperty("shipFromPostalCode")
  private String shipFromPostalCode = null;

  @JsonProperty("alternateTaxId")
  private String alternateTaxId = null;

  @JsonProperty("alternateTaxAmt")
  private String alternateTaxAmt = null;

  @JsonProperty("taxAmt1")
  private String taxAmt1 = null;

  @JsonProperty("taxRate1")
  private String taxRate1 = null;

  @JsonProperty("taxTypeApplied1")
  private String taxTypeApplied1 = null;

  @JsonProperty("grossNetIndicator")
  private String grossNetIndicator = null;

  @JsonProperty("taxAmt2")
  private String taxAmt2 = null;

  @JsonProperty("taxRate2")
  private String taxRate2 = null;

  @JsonProperty("taxTypeApplied2")
  private String taxTypeApplied2 = null;

  @JsonProperty("discountIndicator")
  private String discountIndicator = null;

  @JsonProperty("levelThreeAddress")
  private com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.AddressResource levelThreeAddress = null;

  public LevelThreeDataResource freightAmount(String freightAmount) {
    this.freightAmount = freightAmount;
    return this;
  }

  /**
   * Get freightAmount
   * @return freightAmount
  **/

  public String getFreightAmount() {
    return freightAmount;
  }

  public void setFreightAmount(String freightAmount) {
    this.freightAmount = freightAmount;
  }

  public LevelThreeDataResource dutyAmount(String dutyAmount) {
    this.dutyAmount = dutyAmount;
    return this;
  }

  /**
   * Get dutyAmount
   * @return dutyAmount
  **/

  public String getDutyAmount() {
    return dutyAmount;
  }

  public void setDutyAmount(String dutyAmount) {
    this.dutyAmount = dutyAmount;
  }

  public LevelThreeDataResource discountApplied(String discountApplied) {
    this.discountApplied = discountApplied;
    return this;
  }

  /**
   * Get discountApplied
   * @return discountApplied
  **/

  public String getDiscountApplied() {
    return discountApplied;
  }

  public void setDiscountApplied(String discountApplied) {
    this.discountApplied = discountApplied;
  }

  public LevelThreeDataResource description(String description) {
    this.description = description;
    return this;
  }

  /**
   * Get description
   * @return description
  **/

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public LevelThreeDataResource productCode(String productCode) {
    this.productCode = productCode;
    return this;
  }

  /**
   * Get productCode
   * @return productCode
  **/

  public String getProductCode() {
    return productCode;
  }

  public void setProductCode(String productCode) {
    this.productCode = productCode;
  }

  public LevelThreeDataResource quantity(String quantity) {
    this.quantity = quantity;
    return this;
  }

  /**
   * Get quantity
   * @return quantity
  **/

  public String getQuantity() {
    return quantity;
  }

  public void setQuantity(String quantity) {
    this.quantity = quantity;
  }

  public LevelThreeDataResource unitOfMeasure(String unitOfMeasure) {
    this.unitOfMeasure = unitOfMeasure;
    return this;
  }

  /**
   * Get unitOfMeasure
   * @return unitOfMeasure
  **/

  public String getUnitOfMeasure() {
    return unitOfMeasure;
  }

  public void setUnitOfMeasure(String unitOfMeasure) {
    this.unitOfMeasure = unitOfMeasure;
  }

  public LevelThreeDataResource lineItemTotal(String lineItemTotal) {
    this.lineItemTotal = lineItemTotal;
    return this;
  }

  /**
   * Get lineItemTotal
   * @return lineItemTotal
  **/

  public String getLineItemTotal() {
    return lineItemTotal;
  }

  public void setLineItemTotal(String lineItemTotal) {
    this.lineItemTotal = lineItemTotal;
  }

  public LevelThreeDataResource discountAmount(String discountAmount) {
    this.discountAmount = discountAmount;
    return this;
  }

  /**
   * Get discountAmount
   * @return discountAmount
  **/

  public String getDiscountAmount() {
    return discountAmount;
  }

  public void setDiscountAmount(String discountAmount) {
    this.discountAmount = discountAmount;
  }

  public LevelThreeDataResource itemCommodityCode(String itemCommodityCode) {
    this.itemCommodityCode = itemCommodityCode;
    return this;
  }

  /**
   * Get itemCommodityCode
   * @return itemCommodityCode
  **/

  public String getItemCommodityCode() {
    return itemCommodityCode;
  }

  public void setItemCommodityCode(String itemCommodityCode) {
    this.itemCommodityCode = itemCommodityCode;
  }

  public LevelThreeDataResource unitCost(String unitCost) {
    this.unitCost = unitCost;
    return this;
  }

  /**
   * Get unitCost
   * @return unitCost
  **/

  public String getUnitCost() {
    return unitCost;
  }

  public void setUnitCost(String unitCost) {
    this.unitCost = unitCost;
  }

  public LevelThreeDataResource shipFromPostalCode(String shipFromPostalCode) {
    this.shipFromPostalCode = shipFromPostalCode;
    return this;
  }

  /**
   * Get shipFromPostalCode
   * @return shipFromPostalCode
  **/

  public String getShipFromPostalCode() {
    return shipFromPostalCode;
  }

  public void setShipFromPostalCode(String shipFromPostalCode) {
    this.shipFromPostalCode = shipFromPostalCode;
  }

  public LevelThreeDataResource alternateTaxId(String alternateTaxId) {
    this.alternateTaxId = alternateTaxId;
    return this;
  }

  /**
   * Get alternateTaxId
   * @return alternateTaxId
  **/

  public String getAlternateTaxId() {
    return alternateTaxId;
  }

  public void setAlternateTaxId(String alternateTaxId) {
    this.alternateTaxId = alternateTaxId;
  }

  public LevelThreeDataResource alternateTaxAmt(String alternateTaxAmt) {
    this.alternateTaxAmt = alternateTaxAmt;
    return this;
  }

  /**
   * Get alternateTaxAmt
   * @return alternateTaxAmt
  **/

  public String getAlternateTaxAmt() {
    return alternateTaxAmt;
  }

  public void setAlternateTaxAmt(String alternateTaxAmt) {
    this.alternateTaxAmt = alternateTaxAmt;
  }

  public LevelThreeDataResource taxAmt1(String taxAmt1) {
    this.taxAmt1 = taxAmt1;
    return this;
  }

  /**
   * Get taxAmt1
   * @return taxAmt1
  **/

  public String getTaxAmt1() {
    return taxAmt1;
  }

  public void setTaxAmt1(String taxAmt1) {
    this.taxAmt1 = taxAmt1;
  }

  public LevelThreeDataResource taxRate1(String taxRate1) {
    this.taxRate1 = taxRate1;
    return this;
  }

  /**
   * Get taxRate1
   * @return taxRate1
  **/

  public String getTaxRate1() {
    return taxRate1;
  }

  public void setTaxRate1(String taxRate1) {
    this.taxRate1 = taxRate1;
  }

  public LevelThreeDataResource taxTypeApplied1(String taxTypeApplied1) {
    this.taxTypeApplied1 = taxTypeApplied1;
    return this;
  }

  /**
   * Get taxTypeApplied1
   * @return taxTypeApplied1
  **/

  public String getTaxTypeApplied1() {
    return taxTypeApplied1;
  }

  public void setTaxTypeApplied1(String taxTypeApplied1) {
    this.taxTypeApplied1 = taxTypeApplied1;
  }

  public LevelThreeDataResource grossNetIndicator(String grossNetIndicator) {
    this.grossNetIndicator = grossNetIndicator;
    return this;
  }

  /**
   * Get grossNetIndicator
   * @return grossNetIndicator
  **/

  public String getGrossNetIndicator() {
    return grossNetIndicator;
  }

  public void setGrossNetIndicator(String grossNetIndicator) {
    this.grossNetIndicator = grossNetIndicator;
  }

  public LevelThreeDataResource taxAmt2(String taxAmt2) {
    this.taxAmt2 = taxAmt2;
    return this;
  }

  /**
   * Get taxAmt2
   * @return taxAmt2
  **/

  public String getTaxAmt2() {
    return taxAmt2;
  }

  public void setTaxAmt2(String taxAmt2) {
    this.taxAmt2 = taxAmt2;
  }

  public LevelThreeDataResource taxRate2(String taxRate2) {
    this.taxRate2 = taxRate2;
    return this;
  }

  /**
   * Get taxRate2
   * @return taxRate2
  **/

  public String getTaxRate2() {
    return taxRate2;
  }

  public void setTaxRate2(String taxRate2) {
    this.taxRate2 = taxRate2;
  }

  public LevelThreeDataResource taxTypeApplied2(String taxTypeApplied2) {
    this.taxTypeApplied2 = taxTypeApplied2;
    return this;
  }

  /**
   * Get taxTypeApplied2
   * @return taxTypeApplied2
  **/

  public String getTaxTypeApplied2() {
    return taxTypeApplied2;
  }

  public void setTaxTypeApplied2(String taxTypeApplied2) {
    this.taxTypeApplied2 = taxTypeApplied2;
  }

  public LevelThreeDataResource discountIndicator(String discountIndicator) {
    this.discountIndicator = discountIndicator;
    return this;
  }

  /**
   * Get discountIndicator
   * @return discountIndicator
  **/

  public String getDiscountIndicator() {
    return discountIndicator;
  }

  public void setDiscountIndicator(String discountIndicator) {
    this.discountIndicator = discountIndicator;
  }

  public LevelThreeDataResource levelThreeAddress(com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.AddressResource levelThreeAddress) {
    this.levelThreeAddress = levelThreeAddress;
    return this;
  }

  /**
   * Get levelThreeAddress
   * @return levelThreeAddress
  **/

  @Valid
  public com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.AddressResource getLevelThreeAddress() {
    return levelThreeAddress;
  }

  public void setLevelThreeAddress(AddressResource levelThreeAddress) {
    this.levelThreeAddress = levelThreeAddress;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LevelThreeDataResource levelThreeData = (LevelThreeDataResource) o;
    return Objects.equals(this.freightAmount, levelThreeData.freightAmount) &&
        Objects.equals(this.dutyAmount, levelThreeData.dutyAmount) &&
        Objects.equals(this.discountApplied, levelThreeData.discountApplied) &&
        Objects.equals(this.description, levelThreeData.description) &&
        Objects.equals(this.productCode, levelThreeData.productCode) &&
        Objects.equals(this.quantity, levelThreeData.quantity) &&
        Objects.equals(this.unitOfMeasure, levelThreeData.unitOfMeasure) &&
        Objects.equals(this.lineItemTotal, levelThreeData.lineItemTotal) &&
        Objects.equals(this.discountAmount, levelThreeData.discountAmount) &&
        Objects.equals(this.itemCommodityCode, levelThreeData.itemCommodityCode) &&
        Objects.equals(this.unitCost, levelThreeData.unitCost) &&
        Objects.equals(this.shipFromPostalCode, levelThreeData.shipFromPostalCode) &&
        Objects.equals(this.alternateTaxId, levelThreeData.alternateTaxId) &&
        Objects.equals(this.alternateTaxAmt, levelThreeData.alternateTaxAmt) &&
        Objects.equals(this.taxAmt1, levelThreeData.taxAmt1) &&
        Objects.equals(this.taxRate1, levelThreeData.taxRate1) &&
        Objects.equals(this.taxTypeApplied1, levelThreeData.taxTypeApplied1) &&
        Objects.equals(this.grossNetIndicator, levelThreeData.grossNetIndicator) &&
        Objects.equals(this.taxAmt2, levelThreeData.taxAmt2) &&
        Objects.equals(this.taxRate2, levelThreeData.taxRate2) &&
        Objects.equals(this.taxTypeApplied2, levelThreeData.taxTypeApplied2) &&
        Objects.equals(this.discountIndicator, levelThreeData.discountIndicator) &&
        Objects.equals(this.levelThreeAddress, levelThreeData.levelThreeAddress);
  }

  @Override
  public int hashCode() {
    return Objects.hash(freightAmount, dutyAmount, discountApplied, description, productCode, quantity, unitOfMeasure, lineItemTotal, discountAmount, itemCommodityCode, unitCost, shipFromPostalCode, alternateTaxId, alternateTaxAmt, taxAmt1, taxRate1, taxTypeApplied1, grossNetIndicator, taxAmt2, taxRate2, taxTypeApplied2, discountIndicator, levelThreeAddress);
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
