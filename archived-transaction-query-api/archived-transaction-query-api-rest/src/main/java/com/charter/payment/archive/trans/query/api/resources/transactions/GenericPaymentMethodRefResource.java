package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

/**
 * GenericPaymentMethodRef
 */
@Validated
@ToString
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
