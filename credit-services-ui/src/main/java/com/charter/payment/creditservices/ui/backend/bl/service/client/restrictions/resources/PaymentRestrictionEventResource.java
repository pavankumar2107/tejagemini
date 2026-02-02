package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * PaymentRestrictionEvent
 */
@Validated
public class PaymentRestrictionEventResource {
	
	@JsonProperty("timestamp")
	private OffsetDateTime timestamp = null;

	@JsonProperty("action")
	private String action = null;

	@JsonProperty("note")
	private String note = null;

	@JsonProperty("user")
	private UserResource user = null;

	public PaymentRestrictionEventResource timestamp(OffsetDateTime timestamp) {
		this.timestamp = timestamp;
		return this;
	}

	/**
	 * Time at which the event occurred
	 * @return timestamp
	 **/
	@NotNull
	@Valid
	public OffsetDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(OffsetDateTime timestamp) {
		this.timestamp = timestamp;
	}

	public PaymentRestrictionEventResource action(String action) {
		this.action = action;
		return this;
	}

	/**
	 * Get action
	 * @return action
	 **/
	@NotNull
	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public PaymentRestrictionEventResource note(String note) {
		this.note = note;
		return this;
	}

	/**
	 * Get note
	 * @return note
	 **/
	@NotNull
	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	/**
	 * Get userId
	 * @return userId
	 **/
	@NotNull
	public UserResource getUser() {
		return user;
	}

	public void setUser(UserResource user) {
		this.user = user;
	}

	@Override
	public String toString() {
		return ObjectFormatter.formatToJson(this);
	}
}
