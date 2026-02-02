package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * EFTPaymentMethodRef
 */
@Validated
public class EFTPaymentMethodRefResource extends EFTPaymentMethodResource {
  @JsonProperty("version")
  private String version = null;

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
