package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Indicates the method of payment type (CC or EFT) associated with the Restriction.
 */
public enum MOPTypeResource {
	CC("CC"),
	EFT("EFT");

	private String value;

	MOPTypeResource(String value) {
		this.value = value;
	}

	@Override
	@JsonValue
	public String toString() {
		return String.valueOf(value);
	}

	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static MOPTypeResource fromValue(String text) {
		for (MOPTypeResource b : MOPTypeResource.values()) {
			if (String.valueOf(b.value).equals(text)) {
				return b;
			}
		}
		return null;
	}
}
