package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents the load/ingest of a biller generated set (file) of PaymentRestriction additions.
 */

@Validated
public class PaymentRestrictionReportLoadResource {
	@JsonProperty("filename")
	private String filename = null;

	@JsonProperty("date")
	private LocalDate date = null;

	@JsonProperty("status")
	private LoadStatusResource status = null;

	@JsonProperty("note")
	private String note = null;

	public PaymentRestrictionReportLoadResource filename(String filename) {
		this.filename = filename;
		return this;
	}

	/**
	 * Unique filename that was loaded.
	 * @return filename
	 **/
	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public PaymentRestrictionReportLoadResource date(LocalDate date) {
		this.date = date;
		return this;
	}

	/**
	 * Effective date associated with the file.
	 * @return date
	 **/
	@Valid
	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public PaymentRestrictionReportLoadResource status(LoadStatusResource status) {
		this.status = status;
		return this;
	}

	/**
	 * Get status
	 * @return status
	 **/
	@Valid
	public LoadStatusResource getStatus() {
		return status;
	}

	public void setStatus(LoadStatusResource status) {
		this.status = status;
	}

	public PaymentRestrictionReportLoadResource note(String note) {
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
		PaymentRestrictionReportLoadResource paymentRestrictionReportLoad = (PaymentRestrictionReportLoadResource) o;
		return Objects.equals(this.filename, paymentRestrictionReportLoad.filename) &&
				Objects.equals(this.date, paymentRestrictionReportLoad.date) &&
				Objects.equals(this.status, paymentRestrictionReportLoad.status) &&
				Objects.equals(this.note, paymentRestrictionReportLoad.note);
	}

	@Override
	public int hashCode() {
		return Objects.hash(filename, date, status, note);
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("class PaymentRestrictionReportLoad {\n");

		sb.append("		filename: ").append(toIndentedString(filename)).append("\n");
		sb.append("		date: ").append(toIndentedString(date)).append("\n");
		sb.append("		status: ").append(toIndentedString(status)).append("\n");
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
