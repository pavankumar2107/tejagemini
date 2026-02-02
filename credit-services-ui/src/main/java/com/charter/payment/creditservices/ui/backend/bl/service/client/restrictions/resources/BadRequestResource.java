package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents either a set of request validation errors (error&#x3D;INVALID_REQUEST) or a normal failure to complete the request due to business logic failures, etc. (error&#x3D;UNSUCCESSFUL) (e.g. insufficient funds to process a payment or attempting to edit a non-PENDING payment)
 */
@Validated
public class BadRequestResource {
	@JsonProperty("error")
	private String error = null;
	
	@JsonProperty("timestamp")
	private OffsetDateTime timestamp = null;

	@JsonProperty("errorCode")
	private String errorCode = null;

	@JsonProperty("message")
	private String message = null;

	@JsonProperty("messages")
	@Valid
	private List<String> messages = null;

	public BadRequestResource error(String error) {
		this.error = error;
		return this;
	}

	/**
	 * The type of the error (INVALID_REQUEST or UNSUCCESSFUL).
	 * @return error
	 **/
	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public BadRequestResource timestamp(OffsetDateTime timestamp) {
		this.timestamp = timestamp;
		return this;
	}

	/**
	 * Timestamp for error occurrence.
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

	public BadRequestResource errorCode(String errorCode) {
		this.errorCode = errorCode;
	return this;
	}

	/**
	 * Identifier for a specific known error scenario. May be empty.
	 * @return errorCode
	 **/

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public BadRequestResource message(String message) {
		this.message = message;
		return this;
	}

	/**
	 * (UNSUCCESSFUL) Detailed error message.
	 * @return message
	 **/
	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public BadRequestResource messages(List<String> messages) {
		this.messages = messages;
		return this;
	}

	public BadRequestResource addMessagesItem(String messagesItem) {
		if (this.messages == null) {
			this.messages = new ArrayList<String>();
		}
		this.messages.add(messagesItem);
		return this;
	}

	/**
	 * (INVALID_REQUEST) One or more entries indicating specific validation error conditions. Only present if specific field validation failures were found.
	 * @return messages
	 **/
	public List<String> getMessages() {
		return messages;
	}

	public void setMessages(List<String> messages) {
		this.messages = messages;
	}


	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		BadRequestResource badRequest = (BadRequestResource) o;
		return Objects.equals(this.error, badRequest.error) &&
				Objects.equals(this.timestamp, badRequest.timestamp) &&
				Objects.equals(this.errorCode, badRequest.errorCode) &&
				Objects.equals(this.message, badRequest.message) &&
				Objects.equals(this.messages, badRequest.messages);
	}

	@Override
	public int hashCode() {
		return Objects.hash(error, timestamp, errorCode, message, messages);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class BadRequest {\n");

		sb.append("error: ").append(toIndentedString(error)).append("\n");
		sb.append("timestamp: ").append(toIndentedString(timestamp)).append("\n");
		sb.append("errorCode: ").append(toIndentedString(errorCode)).append("\n");
		sb.append("message: ").append(toIndentedString(message)).append("\n");
		sb.append("messages: ").append(toIndentedString(messages)).append("\n");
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
		return o.toString().replace("\n", "\n");
	}
}
