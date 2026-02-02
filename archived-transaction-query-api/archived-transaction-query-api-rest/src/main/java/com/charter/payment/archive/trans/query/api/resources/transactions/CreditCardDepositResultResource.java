package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

/**
 * CreditCardDepositResult
 */
@Validated
@ToString
public class CreditCardDepositResultResource extends PaymentTransactionResultResource {
  @JsonProperty("generatedCITRefId")
  private String generatedCITRefId = null;

  public CreditCardDepositResultResource generatedCITRefId(String generatedCITRefId) {
    this.generatedCITRefId = generatedCITRefId;
    return this;
  }

  /**
   * Get generatedCITRefId
   * @return generatedCITRefId
  **/

  public String getGeneratedCITRefId() {
    return generatedCITRefId;
  }

  public void setGeneratedCITRefId(String generatedCITRefId) {
    this.generatedCITRefId = generatedCITRefId;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CreditCardDepositResultResource creditCardDepositResult = (CreditCardDepositResultResource) o;
    return Objects.equals(this.generatedCITRefId, creditCardDepositResult.generatedCITRefId) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(generatedCITRefId, super.hashCode());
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
