package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

/**
 * CreditCardTokenizeResult
 */
@Validated
@ToString
public class CreditCardTokenizeResultResource extends PaymentTransactionResultResource {
  @JsonProperty("token")
  private String token = null;

  public CreditCardTokenizeResultResource token(String token) {
    this.token = token;
    return this;
  }

  /**
   * Get token
   * @return token
  **/

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CreditCardTokenizeResultResource creditCardTokenizeResult = (CreditCardTokenizeResultResource) o;
    return Objects.equals(this.token, creditCardTokenizeResult.token) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(token, super.hashCode());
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
