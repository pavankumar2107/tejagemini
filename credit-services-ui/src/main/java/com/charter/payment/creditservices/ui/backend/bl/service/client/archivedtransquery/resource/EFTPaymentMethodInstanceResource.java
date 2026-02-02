package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * EFTPaymentMethodInstance
 */
@Validated
public class EFTPaymentMethodInstanceResource extends EFTPaymentMethodResource {
  @JsonProperty("accountNumber")
  private String accountNumber = null;

  @JsonProperty("routingNumber")
  private String routingNumber = null;

  @JsonProperty("accountHolderName")
  private String accountHolderName = null;

  @JsonProperty("zipcode")
  private String zipcode = null;

  @JsonProperty("version")
  private String version = null;

  @JsonProperty("accountType")
  private EFTAccountTypeResource accountType = null;

  @JsonProperty("pymtMethodStatus")
  private PaymentMethodStatusResource pymtMethodStatus = null;

  public EFTPaymentMethodInstanceResource accountNumber(String accountNumber) {
    this.accountNumber = accountNumber;
    return this;
  }

  /**
   * Get accountNumber
   * @return accountNumber
  **/

  public String getAccountNumber() {
    return accountNumber;
  }

  public void setAccountNumber(String accountNumber) {
    this.accountNumber = accountNumber;
  }

  public EFTPaymentMethodInstanceResource routingNumber(String routingNumber) {
    this.routingNumber = routingNumber;
    return this;
  }

  /**
   * Get routingNumber
   * @return routingNumber
  **/

  public String getRoutingNumber() {
    return routingNumber;
  }

  public void setRoutingNumber(String routingNumber) {
    this.routingNumber = routingNumber;
  }

  public EFTPaymentMethodInstanceResource accountHolderName(String accountHolderName) {
    this.accountHolderName = accountHolderName;
    return this;
  }

  /**
   * Get accountHolderName
   * @return accountHolderName
  **/

  public String getAccountHolderName() {
    return accountHolderName;
  }

  public void setAccountHolderName(String accountHolderName) {
    this.accountHolderName = accountHolderName;
  }

  public EFTPaymentMethodInstanceResource zipcode(String zipcode) {
    this.zipcode = zipcode;
    return this;
  }

  /**
   * Get zipcode
   * @return zipcode
  **/

  public String getZipcode() {
    return zipcode;
  }

  public void setZipcode(String zipcode) {
    this.zipcode = zipcode;
  }

  public EFTPaymentMethodInstanceResource version(String version) {
    this.version = version;
    return this;
  }

  /**
   * Get version
   * @return version
  **/

  public String getVersion() {
    return version;
  }

  public void setVersion(String version) {
    this.version = version;
  }

  public EFTPaymentMethodInstanceResource accountType(EFTAccountTypeResource accountType) {
    this.accountType = accountType;
    return this;
  }

  /**
   * Get accountType
   * @return accountType
  **/

  @Valid
  public EFTAccountTypeResource getAccountType() {
    return accountType;
  }

  public void setAccountType(EFTAccountTypeResource accountType) {
    this.accountType = accountType;
  }

  public EFTPaymentMethodInstanceResource pymtMethodStatus(PaymentMethodStatusResource pymtMethodStatus) {
    this.pymtMethodStatus = pymtMethodStatus;
    return this;
  }

  /**
   * Get pymtMethodStatus
   * @return pymtMethodStatus
  **/

  @Valid
  public PaymentMethodStatusResource getPymtMethodStatus() {
    return pymtMethodStatus;
  }

  public void setPymtMethodStatus(PaymentMethodStatusResource pymtMethodStatus) {
    this.pymtMethodStatus = pymtMethodStatus;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EFTPaymentMethodInstanceResource efTPaymentMethodInstance = (EFTPaymentMethodInstanceResource) o;
    return Objects.equals(this.accountNumber, efTPaymentMethodInstance.accountNumber) &&
        Objects.equals(this.routingNumber, efTPaymentMethodInstance.routingNumber) &&
        Objects.equals(this.accountHolderName, efTPaymentMethodInstance.accountHolderName) &&
        Objects.equals(this.zipcode, efTPaymentMethodInstance.zipcode) &&
        Objects.equals(this.version, efTPaymentMethodInstance.version) &&
        Objects.equals(this.accountType, efTPaymentMethodInstance.accountType) &&
        Objects.equals(this.pymtMethodStatus, efTPaymentMethodInstance.pymtMethodStatus) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(accountNumber, routingNumber, accountHolderName, zipcode, version, accountType, pymtMethodStatus, super.hashCode());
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
