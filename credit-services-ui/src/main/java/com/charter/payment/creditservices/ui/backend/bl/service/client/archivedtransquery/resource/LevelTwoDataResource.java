package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * LevelTwoData
 */
@Validated
public class LevelTwoDataResource {
  @JsonProperty("customerRefNumber")
  private String customerRefNumber = null;

  @JsonProperty("salesTaxAmount")
  private String salesTaxAmount = null;

  @JsonProperty("requestorName")
  private String requestorName = null;

  @JsonProperty("destinationPostalCode")
  private String destinationPostalCode = null;

  @JsonProperty("levelTwoAddress")
  private AddressResource levelTwoAddress = null;

  public LevelTwoDataResource customerRefNumber(String customerRefNumber) {
    this.customerRefNumber = customerRefNumber;
    return this;
  }

  /**
   * Get customerRefNumber
   * @return customerRefNumber
  **/

  public String getCustomerRefNumber() {
    return customerRefNumber;
  }

  public void setCustomerRefNumber(String customerRefNumber) {
    this.customerRefNumber = customerRefNumber;
  }

  public LevelTwoDataResource salesTaxAmount(String salesTaxAmount) {
    this.salesTaxAmount = salesTaxAmount;
    return this;
  }

  /**
   * Get salesTaxAmount
   * @return salesTaxAmount
  **/

  public String getSalesTaxAmount() {
    return salesTaxAmount;
  }

  public void setSalesTaxAmount(String salesTaxAmount) {
    this.salesTaxAmount = salesTaxAmount;
  }

  public LevelTwoDataResource requestorName(String requestorName) {
    this.requestorName = requestorName;
    return this;
  }

  /**
   * Get requestorName
   * @return requestorName
  **/

  public String getRequestorName() {
    return requestorName;
  }

  public void setRequestorName(String requestorName) {
    this.requestorName = requestorName;
  }

  public LevelTwoDataResource destinationPostalCode(String destinationPostalCode) {
    this.destinationPostalCode = destinationPostalCode;
    return this;
  }

  /**
   * Get destinationPostalCode
   * @return destinationPostalCode
  **/

  public String getDestinationPostalCode() {
    return destinationPostalCode;
  }

  public void setDestinationPostalCode(String destinationPostalCode) {
    this.destinationPostalCode = destinationPostalCode;
  }

  public LevelTwoDataResource levelTwoAddress(AddressResource levelTwoAddress) {
    this.levelTwoAddress = levelTwoAddress;
    return this;
  }

  /**
   * Get levelTwoAddress
   * @return levelTwoAddress
  **/

  @Valid
  public AddressResource getLevelTwoAddress() {
    return levelTwoAddress;
  }

  public void setLevelTwoAddress(AddressResource levelTwoAddress) {
    this.levelTwoAddress = levelTwoAddress;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    LevelTwoDataResource levelTwoData = (LevelTwoDataResource) o;
    return Objects.equals(this.customerRefNumber, levelTwoData.customerRefNumber) &&
        Objects.equals(this.salesTaxAmount, levelTwoData.salesTaxAmount) &&
        Objects.equals(this.requestorName, levelTwoData.requestorName) &&
        Objects.equals(this.destinationPostalCode, levelTwoData.destinationPostalCode) &&
        Objects.equals(this.levelTwoAddress, levelTwoData.levelTwoAddress);
  }

  @Override
  public int hashCode() {
    return Objects.hash(customerRefNumber, salesTaxAmount, requestorName, destinationPostalCode, levelTwoAddress);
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
