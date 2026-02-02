package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * PaymentRestriction
 */
@Validated
public class PaymentRestrictionResource {
	@JsonProperty("id")
	private String id = null;

	@JsonProperty("customerIdentity")
	private CustomerIdentityResource customerIdentity = null;

	@JsonProperty("type")
	private MOPTypeResource type = null;

	@JsonProperty("reason")
	private RestrictionReasonResource reason = null;

	@JsonProperty("startDate")
	private LocalDate startDate = null;

	@JsonProperty("endDate")
	private LocalDate endDate = null;

	@JsonProperty("active")
	private Boolean active = null;

	@JsonProperty("events")
	@Valid
	private List<PaymentRestrictionEventResource> events = null;

	public PaymentRestrictionResource id(String id) {
		this.id = id;
		return this;
	}

	/**
	 * Get id
	 * @return id
	 **/
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public PaymentRestrictionResource customerIdentity(CustomerIdentityResource customerIdentity) {
		this.customerIdentity = customerIdentity;
		return this;
	}

	/**
	 * Get customerIdentity
	 * @return customerIdentity
	 **/
	@Valid
	public CustomerIdentityResource getCustomerIdentity() {
		return customerIdentity;
	}

	public void setCustomerIdentity(CustomerIdentityResource customerIdentity) {
		this.customerIdentity = customerIdentity;
	}

	public PaymentRestrictionResource type(MOPTypeResource type) {
		this.type = type;
		return this;
	}

	/**
	 * Get type
	 * @return type
	 **/
	@Valid
	public MOPTypeResource getType() {
		return type;
	}

	public void setType(MOPTypeResource type) {
		this.type = type;
	}

	public PaymentRestrictionResource reason(RestrictionReasonResource reason) {
		this.reason = reason;
		return this;
	}

	/**
	 * Get reason
	 * @return reason
	 **/
	@Valid
	public RestrictionReasonResource getReason() {
		return reason;
	}

	public void setReason(RestrictionReasonResource reason) {
		this.reason = reason;
	}

	public PaymentRestrictionResource startDate(LocalDate startDate) {
		this.startDate = startDate;
		return this;
	}

	/**
	 * Date on which the restriction was started (effective 12:01am)
	 * @return startDate
	 **/
	@Valid
	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public PaymentRestrictionResource endDate(LocalDate endDate) {
		this.endDate = endDate;
		return this;
	}

	/**
	 * Date on which the restriction will be/was ended (effective 11:59pm)
	 * @return endDate
	 **/
	@Valid
	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public PaymentRestrictionResource active(Boolean active) {
		this.active = active;
		return this;
	}

	/**
	 * Provided for convenience.	Indicates if the Restriction is current in force or not.	(endDate in the past).
	 * @return active
	 **/
	public Boolean isActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	public PaymentRestrictionResource events(List<PaymentRestrictionEventResource> events) {
		this.events = events;
		return this;
	}

	public PaymentRestrictionResource addEventsItem(PaymentRestrictionEventResource eventsItem) {
		if (this.events == null) {
			this.events = new ArrayList<PaymentRestrictionEventResource>();
		}
		this.events.add(eventsItem);
		return this;
	}

	/**
	 * Collection of lifecyle events associated with the Restriction.
	 * @return events
	 **/
	@Valid
	public List<PaymentRestrictionEventResource> getEvents() {
		return events;
	}

	public void setEvents(List<PaymentRestrictionEventResource> events) {
		this.events = events;
	}


	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (o == null || getClass() != o.getClass()) {
			return false;
		}
		PaymentRestrictionResource paymentRestriction = (PaymentRestrictionResource) o;
		return Objects.equals(this.id, paymentRestriction.id) &&
				Objects.equals(this.customerIdentity, paymentRestriction.customerIdentity) &&
				Objects.equals(this.type, paymentRestriction.type) &&
				Objects.equals(this.reason, paymentRestriction.reason) &&
				Objects.equals(this.startDate, paymentRestriction.startDate) &&
				Objects.equals(this.endDate, paymentRestriction.endDate) &&
				Objects.equals(this.active, paymentRestriction.active) &&
				Objects.equals(this.events, paymentRestriction.events);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, customerIdentity, type, reason, startDate, endDate, active, events);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class PaymentRestriction {\n");

		sb.append("		id: ").append(toIndentedString(id)).append("\n");
		sb.append("		customerIdentity: ").append(toIndentedString(customerIdentity)).append("\n");
		sb.append("		type: ").append(toIndentedString(type)).append("\n");
		sb.append("		reason: ").append(toIndentedString(reason)).append("\n");
		sb.append("		startDate: ").append(toIndentedString(startDate)).append("\n");
		sb.append("		endDate: ").append(toIndentedString(endDate)).append("\n");
		sb.append("		active: ").append(toIndentedString(active)).append("\n");
		sb.append("		events: ").append(toIndentedString(events)).append("\n");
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
