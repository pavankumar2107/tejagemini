package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * PaymentMethod
 */
@Validated
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "paymentMethodType", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = CardPaymentMethodResource.class, name = "Card"),
        @JsonSubTypes.Type(value = EFTPaymentMethodResource.class, name = "EFT")
})
public class PaymentMethodResource {
    @JsonProperty("spmId")
    private String spmId = null;

    @JsonProperty("paymentMethodName")
    private String paymentMethodName = null;

    @Valid
    @JsonProperty("paymentChargeType")
    private List<PaymentChargeTypeResource> paymentChargeType = null;

    @JsonProperty("createdBy")
    private String createdBy = null;

    @JsonProperty("createdDate")
    private LocalDate createdDate = null;

    @JsonProperty("modifiedBy")
    private String modifiedBy = null;

    @JsonProperty("modifiedDate")
    private LocalDate modifiedDate = null;

    @JsonProperty("lastFourNumbers")
    private String lastFourNumbers = null;

    @JsonProperty("invalidReason")
    private InvalidReasonResource invalidReason = null;

    @JsonProperty("providerName")
    private String providerName = null;

    @JsonProperty("providerData")
    private List<ProviderDataResource> providerData = null;

    public PaymentMethodResource spmId(String spmId) {
        this.spmId = spmId;
        return this;
    }

    /**
     * Unique identifier assigned by the stored payment method system. (Read-Only)
     *
     * @return spmId
     **/
    public String getSpmId() {
        return spmId;
    }

    public void setSpmId(String spmId) {
        this.spmId = spmId;
    }

    public PaymentMethodResource paymentMethodName(String paymentMethodName) {
        this.paymentMethodName = paymentMethodName;
        return this;
    }

    /**
     * User-entered nickname for this stored payment method. Must be provided or an empty string (defaults payment method name to CC/EFT type + lastFour)
     *
     * @return paymentMethodName
     **/
    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public void setPaymentMethodName(String paymentMethodName) {
        this.paymentMethodName = paymentMethodName;
    }

    public PaymentMethodResource paymentChargeType(List<PaymentChargeTypeResource> paymentChargeType) {
        this.paymentChargeType = paymentChargeType;
        return this;
    }

    public PaymentMethodResource addPaymentChargeTypeItem(PaymentChargeTypeResource paymentChargeTypeItem) {
        if (this.paymentChargeType == null) {
            this.paymentChargeType = new ArrayList<>();
        }
        this.paymentChargeType.add(paymentChargeTypeItem);
        return this;
    }

    /**
     * Cannot contain AUTOPAY chargeType except in GET results
     *
     * @return paymentChargeType
     **/
    @Valid
    public List<PaymentChargeTypeResource> getPaymentChargeType() {
        return paymentChargeType;
    }

    public void setPaymentChargeType(List<PaymentChargeTypeResource> paymentChargeType) {
        this.paymentChargeType = paymentChargeType;
    }

    public PaymentMethodResource createdBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    /**
     * Read-only
     *
     * @return createdBy
     **/
    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public PaymentMethodResource createdDate(LocalDate createdDate) {
        this.createdDate = createdDate;
        return this;
    }

    /**
     * Read-only
     *
     * @return createdDate
     **/
    @Valid
    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public PaymentMethodResource modifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
        return this;
    }

    /**
     * Read-only
     *
     * @return modifiedBy
     **/
    public String getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public PaymentMethodResource modifiedDate(LocalDate modifiedDate) {
        this.modifiedDate = modifiedDate;
        return this;
    }

    /**
     * Read-only
     *
     * @return modifiedDate
     **/
    @Valid
    public LocalDate getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(LocalDate modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public PaymentMethodResource lastFourNumbers(String lastFourNumbers) {
        this.lastFourNumbers = lastFourNumbers;
        return this;
    }

    /**
     * The last four numbers of the stored EFT accountNumber or CC cardNumber. Read-only.
     *
     * @return lastFourNumbers
     **/
    public String getLastFourNumbers() {
        return lastFourNumbers;
    }

    public void setLastFourNumbers(String lastFourNumbers) {
        this.lastFourNumbers = lastFourNumbers;
    }

    public PaymentMethodResource invalidReason(InvalidReasonResource invalidReason) {
        this.invalidReason = invalidReason;
        return this;
    }

    /**
     * Get invalidReason
     *
     * @return invalidReason
     **/
    @Valid
    public InvalidReasonResource getInvalidReason() {
        return invalidReason;
    }

    public void setInvalidReason(InvalidReasonResource invalidReason) {
        this.invalidReason = invalidReason;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public PaymentMethodResource providerName(String providerName) {
        this.providerName = providerName;
        return this;
    }

    public List<ProviderDataResource> getProviderData() {
        return providerData;
    }

    public void setProviderData(List<ProviderDataResource> providerData) {
        this.providerData = providerData;
    }

    public PaymentMethodResource providerData(List<ProviderDataResource> providerData) {
        this.providerData = providerData;
        return this;
    }

    public boolean isInvalid() {
        return invalidReason != null && invalidReason.getInvalidReasonDescription() != null;
    }

	protected String generateLastFour(String s) {
		if (s == null) return null;
		return s.length() > 4 ? s.substring(s.length() - 4) : s;
	}

    @Override
    public int hashCode() {
        return Objects.hash(spmId, paymentMethodName, paymentChargeType, createdBy, createdDate, modifiedBy, modifiedDate, lastFourNumbers, invalidReason, providerName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PaymentMethodResource paymentMethod = (PaymentMethodResource) o;
        return Objects.equals(this.spmId, paymentMethod.spmId) &&
                Objects.equals(this.paymentMethodName, paymentMethod.paymentMethodName) &&
                Objects.equals(this.paymentChargeType, paymentMethod.paymentChargeType) &&
                Objects.equals(this.createdBy, paymentMethod.createdBy) &&
                Objects.equals(this.createdDate, paymentMethod.createdDate) &&
                Objects.equals(this.modifiedBy, paymentMethod.modifiedBy) &&
                Objects.equals(this.modifiedDate, paymentMethod.modifiedDate) &&
                Objects.equals(this.lastFourNumbers, paymentMethod.lastFourNumbers) &&
                Objects.equals(this.invalidReason, paymentMethod.invalidReason) &&
                Objects.equals(this.providerName, paymentMethod.providerName);
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
