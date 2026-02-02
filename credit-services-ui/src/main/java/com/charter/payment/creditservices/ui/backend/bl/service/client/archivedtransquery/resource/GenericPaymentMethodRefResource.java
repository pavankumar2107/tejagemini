package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * GenericPaymentMethodRef
 */
@Validated
public class GenericPaymentMethodRefResource {
  @JsonProperty("paymentMethodId")
  private String paymentMethodId = null;

  @JsonProperty("version")
  private Integer version = null;

  public GenericPaymentMethodRefResource paymentMethodId(String paymentMethodId) {
    this.paymentMethodId = paymentMethodId;
    return this;
  }

  /**
   * Get paymentMethodId
   * @return paymentMethodId
  **/

  public String getPaymentMethodId() {
    return paymentMethodId;
  }

  public void setPaymentMethodId(String paymentMethodId) {
    this.paymentMethodId = paymentMethodId;
  }

  public GenericPaymentMethodRefResource version(Integer version) {
    this.version = version;
    return this;
  }

  /**
   * Get version
   * @return version
  **/

  public Integer getVersion() {
    return version;
  }

  public void setVersion(Integer version) {
    this.version = version;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    GenericPaymentMethodRefResource genericPaymentMethodRef = (GenericPaymentMethodRefResource) o;
    return Objects.equals(this.paymentMethodId, genericPaymentMethodRef.paymentMethodId) &&
        Objects.equals(this.version, genericPaymentMethodRef.version);
  }

  @Override
  public int hashCode() {
    return Objects.hash(paymentMethodId, version);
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
