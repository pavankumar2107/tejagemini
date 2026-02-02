package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * CreditCardTokenizeResult
 */
@Validated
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
