package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * TokenizedCCPaymentMethodRef
 */
@Validated
public class TokenizedCCPaymentMethodRefResource extends CreditCardPaymentMethodResource {
  @JsonProperty("version")
  private Integer version = null;

  @JsonProperty("lastFour")
  private String lastFour = null;

  public TokenizedCCPaymentMethodRefResource version(Integer version) {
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

  public TokenizedCCPaymentMethodRefResource lastFour(String lastFour) {
    this.lastFour = lastFour;
    return this;
  }

  /**
   * Get lastFour
   * @return lastFour
  **/

  public String getLastFour() {
    return lastFour;
  }

  public void setLastFour(String lastFour) {
    this.lastFour = lastFour;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TokenizedCCPaymentMethodRefResource tokenizedCCPaymentMethodRef = (TokenizedCCPaymentMethodRefResource) o;
    return Objects.equals(this.version, tokenizedCCPaymentMethodRef.version) &&
        Objects.equals(this.lastFour, tokenizedCCPaymentMethodRef.lastFour) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(version, lastFour, super.hashCode());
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
