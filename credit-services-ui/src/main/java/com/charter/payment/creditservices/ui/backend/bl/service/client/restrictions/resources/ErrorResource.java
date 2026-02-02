package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Represents an unexpected error state encountered while processing the request. This may indicate an inability to reach another service or some internal processing error that is not related to the request or its content.
 */
@Validated
public class ErrorResource {
	@JsonProperty("error")
	private String error = null;

	@JsonProperty("timestamp")
	private OffsetDateTime timestamp = null;

	@JsonProperty("message")
	private String message = null;

	@JsonProperty("details")
	private ErrorDetailsResource details = null;

	public ErrorResource error(String error) {
		this.error = error;
		return this;
	}

	/**
	 * The type of the error (one of INTERNAL_SERVER_ERROR, RESOURCE_UNAVAILABLE).
	 * @return error
	 **/
	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public ErrorResource timestamp(OffsetDateTime timestamp) {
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

	public ErrorResource message(String message) {
		this.message = message;
		return this;
	}

	/**
	 * Detailed description of the error. May include suggestions for handling the error.
	 * @return message
	 **/
	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public ErrorResource details(ErrorDetailsResource details) {
		this.details = details;
		return this;
	}

	/**
	 * Get details
	 * @return details
	 **/
	
	@Valid
	public ErrorDetailsResource getDetails() {
		return details;
	}

	public void setDetails(ErrorDetailsResource details) {
		this.details = details;
	}


	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ErrorResource error = (ErrorResource) o;
		return Objects.equals(this.error, error.error) &&
				Objects.equals(this.timestamp, error.timestamp) &&
				Objects.equals(this.message, error.message) &&
				Objects.equals(this.details, error.details);
	}

	@Override
	public int hashCode() {
		return Objects.hash(error, timestamp, message, details);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class Error {\n");

		sb.append("		error: ").append(toIndentedString(error)).append("\n");
		sb.append("		timestamp: ").append(toIndentedString(timestamp)).append("\n");
		sb.append("		message: ").append(toIndentedString(message)).append("\n");
		sb.append("		details: ").append(toIndentedString(details)).append("\n");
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
