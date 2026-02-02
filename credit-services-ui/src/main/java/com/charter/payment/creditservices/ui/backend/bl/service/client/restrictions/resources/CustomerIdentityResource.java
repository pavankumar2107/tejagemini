package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

/**
 * CustomerIdentity
 */
@Validated
public class CustomerIdentityResource {
	@JsonProperty("billingAccountNumber")
	private String billingAccountNumber = null;

	@JsonProperty("spectrumCoreDivisionId")
	private String spectrumCoreDivisionId = null;

	@JsonProperty("soloAccountNumber")
	private Long soloAccountNumber = null;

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

	public CustomerIdentityResource spectrumCoreDivisionId(String spectrumCoreDivisionId) {
		this.spectrumCoreDivisionId = spectrumCoreDivisionId;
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
	* Future use.  Would contain the solo-customer-id or UCAN.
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

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class CustomerIdentity {\n");

		sb.append("    billingAccountNumber: ").append(toIndentedString(billingAccountNumber)).append("\n");
		sb.append("    spectrumCoreDivisionId: ").append(toIndentedString(spectrumCoreDivisionId)).append("\n");
		sb.append("    soloAccountNumber: ").append(toIndentedString(soloAccountNumber)).append("\n");
		sb.append("    identity: ").append(toIndentedString(identity)).append("\n");
		sb.append("}");
		return sb.toString();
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
