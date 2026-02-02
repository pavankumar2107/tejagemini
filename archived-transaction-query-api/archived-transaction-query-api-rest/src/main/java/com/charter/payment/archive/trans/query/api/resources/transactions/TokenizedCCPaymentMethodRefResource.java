package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.time.YearMonth;
import java.util.Objects;

/**
 * TokenizedCCPaymentMethodRef
 */
@Validated
@ToString
public class TokenizedCCPaymentMethodRefResource extends CreditCardPaymentMethodResource {
  @JsonProperty("version")
  private Integer version = null;

  @JsonProperty("lastFour")
  private String lastFour = null;

  TokenizedCCPaymentMethodRefResource(String paymentMethodId, CreditCardTypeResource cardType, YearMonth expDate, String providerName, String cardholderName, String billingZip) {
    super(paymentMethodId, cardType, expDate, providerName, cardholderName, billingZip);
  }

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
