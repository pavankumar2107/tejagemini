package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Indicates the reason that the Restriction was generated.
 */
public enum RestrictionReasonResource {
	RETURN_REJECT_FIRST("RETURN_REJECT_FIRST"),
	RETURN_REJECT_SECOND_IN_6_MONTHS("RETURN_REJECT_SECOND_IN_6_MONTHS"),
	RETURN_REJECT_THIRD_IN_6_MONTHS("RETURN_REJECT_THIRD_IN_6_MONTHS"),
	RETURN_REJECT_3X_MRR("RETURN_REJECT_3X_MRR"),
	CHARGEBACK_THIRD_IN_6_MONTHS("CHARGEBACK_THIRD_IN_6_MONTHS"),
	SUSPECTED_FRAUD("SUSPECTED_FRAUD"),
	AUTOMATED_SUSPECTED_FRAUD("AUTOMATED_SUSPECTED_FRAUD");

	private String value;

	RestrictionReasonResource(String value) {
		this.value = value;
	}

	@Override
	@JsonValue
	public String toString() {
		return String.valueOf(value);
	}

	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static RestrictionReasonResource fromValue(String text) {
		for (RestrictionReasonResource b : RestrictionReasonResource.values()) {
			if (String.valueOf(b.value).equals(text)) {
				return b;
			}
		}
		return null;
	}
}
