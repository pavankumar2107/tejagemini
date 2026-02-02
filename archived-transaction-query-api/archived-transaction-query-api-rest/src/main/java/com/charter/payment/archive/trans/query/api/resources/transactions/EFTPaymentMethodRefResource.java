package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

/**
 * EFTPaymentMethodRef
 */
@Validated
@ToString
public class EFTPaymentMethodRefResource extends EFTPaymentMethodResource {
  @JsonProperty("version")
  private String version = null;

  EFTPaymentMethodRefResource(String paymentMethodId, String providerName, String accountNumber) {
    super(paymentMethodId, providerName, accountNumber);
  }

  public EFTPaymentMethodRefResource version(String version) {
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


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    EFTPaymentMethodRefResource efTPaymentMethodRef = (EFTPaymentMethodRefResource) o;
    return Objects.equals(this.version, efTPaymentMethodRef.version) &&
        super.equals(o);
  }

  @Override
  public int hashCode() {
    return Objects.hash(version, super.hashCode());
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
