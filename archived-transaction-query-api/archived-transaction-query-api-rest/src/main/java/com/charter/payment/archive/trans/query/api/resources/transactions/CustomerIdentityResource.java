package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.util.Objects;

/**
 * CustomerIdentity
 */
@Builder
@NoArgsConstructor
@Validated
@ToString
public class CustomerIdentityResource {
  @JsonProperty("billingAccountNumber")
  private String billingAccountNumber = null;

  @JsonProperty("spectrumCoreDivisionId")
  private String spectrumCoreDivisionId = null;

  @JsonProperty("soloAccountNumber")
  private Long soloAccountNumber = null;

  public CustomerIdentityResource(String billingAccountNumber, String spectrumCoreDivisionId, Long soloAccountNumber, String identity) {
    this.billingAccountNumber = billingAccountNumber;
    this.spectrumCoreDivisionId = spectrumCoreDivisionId;
    this.soloAccountNumber = soloAccountNumber;
    this.identity = identity;
  }

  @JsonProperty("identity")
  private String identity = null;

  public CustomerIdentityResource billingAccountNumber(String billingAccountNumber) {
    this.billingAccountNumber = billingAccountNumber;
    return this;
  }

  /**
   * Get billingAccountNumber
   * @return billingAccountNumber
  **/

  public String getBillingAccountNumber() {
    return billingAccountNumber;
  }

  public void setBillingAccountNumber(String billingAccountNumber) {
    this.billingAccountNumber = billingAccountNumber;
  }

  public CustomerIdentityResource spcDivisionId(String spcDivisionId) {
    this.spectrumCoreDivisionId = spcDivisionId;
    return this;
  }

  /**
   * Get spectrumCoreDivisionId
   * @return spectrumCoreDivisionId
  **/

  public String getSpectrumCoreDivisionId() {
    return spectrumCoreDivisionId;
  }

  public void setSpectrumCoreDivisionId(String spectrumCoreDivisionId) {
    this.spectrumCoreDivisionId = spectrumCoreDivisionId;
  }

  public CustomerIdentityResource soloAccountNumber(Long soloAccountNumber) {
    this.soloAccountNumber = soloAccountNumber;
    return this;
  }

  /**
   * Get soloAccountNumber
   * @return soloAccountNumber
  **/

  @Valid
  public Long getSoloAccountNumber() {
    return soloAccountNumber;
  }

  public void setSoloAccountNumber(Long soloAccountNumber) {
    this.soloAccountNumber = soloAccountNumber;
  }

  public CustomerIdentityResource identity(String identity) {
    this.identity = identity;
    return this;
  }

  /**
   * Get identity
   * @return identity
  **/

  public String getIdentity() {
    return identity;
  }

  public void setIdentity(String identity) {
    this.identity = identity;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CustomerIdentityResource customerIdentity = (CustomerIdentityResource) o;
    return Objects.equals(this.billingAccountNumber, customerIdentity.billingAccountNumber) &&
        Objects.equals(this.spectrumCoreDivisionId, customerIdentity.spectrumCoreDivisionId) &&
        Objects.equals(this.soloAccountNumber, customerIdentity.soloAccountNumber) &&
        Objects.equals(this.identity, customerIdentity.identity);
  }

  @Override
  public int hashCode() {
    return Objects.hash(billingAccountNumber, spectrumCoreDivisionId, soloAccountNumber, identity);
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
