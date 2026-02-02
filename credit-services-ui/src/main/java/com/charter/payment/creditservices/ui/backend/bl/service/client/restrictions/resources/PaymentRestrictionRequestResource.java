package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.util.Objects;

/**
 * wrapper for posting/patching a PaymentRestriction along with a note to be captured on the PaymentRestrictionEvent.
 */
@Validated
public class PaymentRestrictionRequestResource {
	@JsonProperty("paymentRestriction")
	private PaymentRestrictionResource paymentRestriction = null;

	@JsonProperty("note")
	private String note = null;

	public PaymentRestrictionRequestResource paymentRestriction(PaymentRestrictionResource paymentRestriction) {
		this.paymentRestriction = paymentRestriction;
		return this;
	}

	/**
	 * Get paymentRestriction
	 * @return paymentRestriction
	 **/
	@Valid
	public PaymentRestrictionResource getPaymentRestriction() {
		return paymentRestriction;
	}

	public void setPaymentRestriction(PaymentRestrictionResource paymentRestriction) {
		this.paymentRestriction = paymentRestriction;
	}

	public PaymentRestrictionRequestResource note(String note) {
		this.note = note;
		return this;
	}

	/**
	 * Get note
	 * @return note
	 **/
	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}


	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		PaymentRestrictionRequestResource paymentRestrictionRequest = (PaymentRestrictionRequestResource) o;
		return Objects.equals(this.paymentRestriction, paymentRestrictionRequest.paymentRestriction) &&
				Objects.equals(this.note, paymentRestrictionRequest.note);
	}

	@Override
	public int hashCode() {
		return Objects.hash(paymentRestriction, note);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class PaymentRestrictionRequest {\n");

		sb.append("		paymentRestriction: ").append(toIndentedString(paymentRestriction)).append("\n");
		sb.append("		note: ").append(toIndentedString(note)).append("\n");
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
		return o.toString().replace("\n", "\n		");
	}
}
