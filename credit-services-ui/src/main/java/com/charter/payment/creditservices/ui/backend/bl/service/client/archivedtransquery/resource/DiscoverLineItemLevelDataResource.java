package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * DiscoverLineItemLevelData
 */
@Validated
public class DiscoverLineItemLevelDataResource {
  @JsonProperty("taxAmount")
  private String taxAmount = null;

  @JsonProperty("itemCommodityCode")
  private String itemCommodityCode = null;

  @JsonProperty("productCode")
  private String productCode = null;

  @JsonProperty("description")
  private String description = null;

  @JsonProperty("discRate")
  private String discRate = null;

  @JsonProperty("unitOfMeasure")
  private String unitOfMeasure = null;

  @JsonProperty("unitCost")
  private String unitCost = null;

  @JsonProperty("quantity")
  private String quantity = null;

  @JsonProperty("taxRate")
  private String taxRate = null;

  @JsonProperty("lineItemTotal")
  private String lineItemTotal = null;

  public DiscoverLineItemLevelDataResource taxAmount(String taxAmount) {
    this.taxAmount = taxAmount;
    return this;
  }

  /**
   * Get taxAmount
   * @return taxAmount
  **/

  public String getTaxAmount() {
    return taxAmount;
  }

  public void setTaxAmount(String taxAmount) {
    this.taxAmount = taxAmount;
  }

  public DiscoverLineItemLevelDataResource itemCommodityCode(String itemCommodityCode) {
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

  public DiscoverLineItemLevelDataResource productCode(String productCode) {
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

  public DiscoverLineItemLevelDataResource description(String description) {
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

  public DiscoverLineItemLevelDataResource discRate(String discRate) {
    this.discRate = discRate;
    return this;
  }

  /**
   * Get discRate
   * @return discRate
  **/

  public String getDiscRate() {
    return discRate;
  }

  public void setDiscRate(String discRate) {
    this.discRate = discRate;
  }

  public DiscoverLineItemLevelDataResource unitOfMeasure(String unitOfMeasure) {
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

  public DiscoverLineItemLevelDataResource unitCost(String unitCost) {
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

  public DiscoverLineItemLevelDataResource quantity(String quantity) {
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

  public DiscoverLineItemLevelDataResource taxRate(String taxRate) {
    this.taxRate = taxRate;
    return this;
  }

  /**
   * Get taxRate
   * @return taxRate
  **/

  public String getTaxRate() {
    return taxRate;
  }

  public void setTaxRate(String taxRate) {
    this.taxRate = taxRate;
  }

  public DiscoverLineItemLevelDataResource lineItemTotal(String lineItemTotal) {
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


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    DiscoverLineItemLevelDataResource discoverLineItemLevelData = (DiscoverLineItemLevelDataResource) o;
    return Objects.equals(this.taxAmount, discoverLineItemLevelData.taxAmount) &&
        Objects.equals(this.itemCommodityCode, discoverLineItemLevelData.itemCommodityCode) &&
        Objects.equals(this.productCode, discoverLineItemLevelData.productCode) &&
        Objects.equals(this.description, discoverLineItemLevelData.description) &&
        Objects.equals(this.discRate, discoverLineItemLevelData.discRate) &&
        Objects.equals(this.unitOfMeasure, discoverLineItemLevelData.unitOfMeasure) &&
        Objects.equals(this.unitCost, discoverLineItemLevelData.unitCost) &&
        Objects.equals(this.quantity, discoverLineItemLevelData.quantity) &&
        Objects.equals(this.taxRate, discoverLineItemLevelData.taxRate) &&
        Objects.equals(this.lineItemTotal, discoverLineItemLevelData.lineItemTotal);
  }

  @Override
  public int hashCode() {
    return Objects.hash(taxAmount, itemCommodityCode, productCode, description, discRate, unitOfMeasure, unitCost, quantity, taxRate, lineItemTotal);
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
