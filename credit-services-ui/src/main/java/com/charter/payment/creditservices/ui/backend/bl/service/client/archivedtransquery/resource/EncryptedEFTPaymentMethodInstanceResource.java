package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * EncryptedEFTPaymentMethodInstance
 */
@Validated
public class EncryptedEFTPaymentMethodInstanceResource extends EFTPaymentMethodResource {
  @JsonProperty("encAccountNumber")
  private String encAccountNumber = null;

  @JsonProperty("encRoutingNumber")
  private String encRoutingNumber = null;

  @JsonProperty("encryptScheme")
  private String encryptScheme = null;

  @JsonProperty("encryptKeyId")
  private String encryptKeyId = null;

  @JsonProperty("encryptSecret")
  private String encryptSecret = null;

  public EncryptedEFTPaymentMethodInstanceResource encAccountNumber(String encAccountNumber) {
    this.encAccountNumber = encAccountNumber;
    return this;
  }

  /**
   * Get encAccountNumber
   * @return encAccountNumber
  **/

  public String getEncAccountNumber() {
    return encAccountNumber;
  }

  public void setEncAccountNumber(String encAccountNumber) {
    this.encAccountNumber = encAccountNumber;
  }

  public EncryptedEFTPaymentMethodInstanceResource encRoutingNumber(String encRoutingNumber) {
    this.encRoutingNumber = encRoutingNumber;
    return this;
  }

  /**
   * Get encRoutingNumber
   * @return encRoutingNumber
  **/

  public String getEncRoutingNumber() {
    return encRoutingNumber;
  }

  public void setEncRoutingNumber(String encRoutingNumber) {
    this.encRoutingNumber = encRoutingNumber;
  }

  public EncryptedEFTPaymentMethodInstanceResource encryptScheme(String encryptScheme) {
    this.encryptScheme = encryptScheme;
    return this;
  }

  /**
   * Get encryptScheme
   * @return encryptScheme
  **/

  public String getEncryptScheme() {
    return encryptScheme;
  }

  public void setEncryptScheme(String encryptScheme) {
    this.encryptScheme = encryptScheme;
  }

  public EncryptedEFTPaymentMethodInstanceResource encryptKeyId(String encryptKeyId) {
    this.encryptKeyId = encryptKeyId;
    return this;
  }

  /**
   * Get encryptKeyId
   * @return encryptKeyId
  **/

  public String getEncryptKeyId() {
    return encryptKeyId;
  }

  public void setEncryptKeyId(String encryptKeyId) {
    this.encryptKeyId = encryptKeyId;
  }

  public EncryptedEFTPaymentMethodInstanceResource encryptSecret(String encryptSecret) {
    this.encryptSecret = encryptSecret;
    return this;
  }

  /**
   * Get encryptSecret
   * @return encryptSecret
  **/

  public String getEncryptSecret() {
    return encryptSecret;
  }

  public void setEncryptSecret(String encryptSecret) {
    this.encryptSecret = encryptSecret;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EncryptedEFTPaymentMethodInstanceResource encryptedEFTPaymentMethodInstance = (EncryptedEFTPaymentMethodInstanceResource) o;
    return Objects.equals(this.encAccountNumber, encryptedEFTPaymentMethodInstance.encAccountNumber) &&
        Objects.equals(this.encRoutingNumber, encryptedEFTPaymentMethodInstance.encRoutingNumber) &&
        Objects.equals(this.encryptScheme, encryptedEFTPaymentMethodInstance.encryptScheme) &&
        Objects.equals(this.encryptKeyId, encryptedEFTPaymentMethodInstance.encryptKeyId) &&
        Objects.equals(this.encryptSecret, encryptedEFTPaymentMethodInstance.encryptSecret) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(encAccountNumber, encRoutingNumber, encryptScheme, encryptKeyId, encryptSecret, super.hashCode());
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
