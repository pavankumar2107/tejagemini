package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import java.util.Objects;

/**
 * ErrorDetails
 */
@Validated
public class ErrorDetailsResource {
	@JsonProperty("resourceName")
	private String resourceName = null;

	@JsonProperty("errorCode")
	private String errorCode = null;

	@JsonProperty("errorInstanceId")
	private String errorInstanceId = null;

	@JsonProperty("retryable")
	private Boolean retryable = null;

	public ErrorDetailsResource resourceName(String resourceName) {
		this.resourceName = resourceName;
		return this;
	}

	/**
	 * (RESOURCE_UNAVAILABLE) Name of unavailable resource
	 * @return resourceName
	 **/
	public String getResourceName() {
		return resourceName;
	}

	public void setResourceName(String resourceName) {
		this.resourceName = resourceName;
	}

	public ErrorDetailsResource errorCode(String errorCode) {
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

	public ErrorDetailsResource errorInstanceId(String errorInstanceId) {
		this.errorInstanceId = errorInstanceId;
		return this;
	}

	/**
	 * Unique value for locating this error in logs and for correlating the error with alerting and fallout.
	 * @return errorInstanceId
	 **/
	public String getErrorInstanceId() {
		return errorInstanceId;
	}

	public void setErrorInstanceId(String errorInstanceId) {
		this.errorInstanceId = errorInstanceId;
	}

	public ErrorDetailsResource retryable(Boolean retryable) {
		this.retryable = retryable;
		return this;
	}

	/**
	 * Indicates if a failed request can be safely retried at a later time.	False if the error is such that retrying would not result in a different outcome or would result in additional fallout being generated.
	 * @return retryable
	 **/
	public Boolean isRetryable() {
		return retryable;
	}

	public void setRetryable(Boolean retryable) {
		this.retryable = retryable;
	}


	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		ErrorDetailsResource errorDetails = (ErrorDetailsResource) o;
		return Objects.equals(this.resourceName, errorDetails.resourceName) &&
				Objects.equals(this.errorCode, errorDetails.errorCode) &&
				Objects.equals(this.errorInstanceId, errorDetails.errorInstanceId) &&
				Objects.equals(this.retryable, errorDetails.retryable);
	}

	@Override
	public int hashCode() {
		return Objects.hash(resourceName, errorCode, errorInstanceId, retryable);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class ErrorDetails {\n");

		sb.append("		resourceName: ").append(toIndentedString(resourceName)).append("\n");
		sb.append("		errorCode: ").append(toIndentedString(errorCode)).append("\n");
		sb.append("		errorInstanceId: ").append(toIndentedString(errorInstanceId)).append("\n");
		sb.append("		retryable: ").append(toIndentedString(retryable)).append("\n");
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
