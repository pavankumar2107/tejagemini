package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Gets or Sets LoadStatus
 */
public enum LoadStatusResource {
	PROCESSING("PROCESSING"),
	SUCCESS("SUCCESS"),
	FAILURE_RETRY("FAILURE_RETRY"),
	FAILURE("FAILURE");

	private String value;

	LoadStatusResource(String value) {
		this.value = value;
	}

	@Override
	@JsonValue
	public String toString() {
		return String.valueOf(value);
	}

	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static LoadStatusResource fromValue(String text) {
		for (LoadStatusResource b : LoadStatusResource.values()) {
			if (String.valueOf(b.value).equals(text)) {
				return b;
			}
		}
		return null;
	}
}
