package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * PaymentMethodUpdate
 */
@Validated
public class PaymentMethodUpdateResource {
    @JsonProperty("paymentMethodName")
    private String paymentMethodName = null;

    @JsonProperty("paymentChargeType")
    @Valid
    private List<PaymentChargeTypeResource> paymentChargeType = null;

    @JsonProperty("expirationDate")
    private String expirationDate = null;

    @JsonProperty("billingZip")
    private String billingZip = null;

    @JsonProperty("cardholderName")
    private String cardholderName = null;

    @JsonProperty("citTransactionId")
    private String citTransactionId = null;

    public PaymentMethodUpdateResource paymentMethodName(String paymentMethodName) {
        this.paymentMethodName = paymentMethodName;
        return this;
    }

    /**
     * User-entered nickname for this stored payment method
     *
     * @return paymentMethodName
     **/
    public String getPaymentMethodName() {
        return paymentMethodName;
    }

    public void setPaymentMethodName(String paymentMethodName) {
        this.paymentMethodName = paymentMethodName;
    }

    public PaymentMethodUpdateResource paymentChargeType(List<PaymentChargeTypeResource> paymentChargeType) {
        this.paymentChargeType = paymentChargeType;
        return this;
    }

    public PaymentMethodUpdateResource addPaymentChargeTypeItem(PaymentChargeTypeResource paymentChargeTypeItem) {
        if (this.paymentChargeType == null) {
            this.paymentChargeType = new ArrayList<PaymentChargeTypeResource>();
        }
        this.paymentChargeType.add(paymentChargeTypeItem);
        return this;
    }

    /**
     * Desired set of assigned chargeTypes.  Cannot contain AUTOPAY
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

    public PaymentMethodUpdateResource expirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
        return this;
    }

    /**
     * Format should match \"YYYY-MM\"
     *
     * @return expirationDate
     **/
    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    public PaymentMethodUpdateResource billingZip(String billingZip) {
        this.billingZip = billingZip;
        return this;
    }

    /**
     * Get billingZip
     *
     * @return billingZip
     **/
    public String getBillingZip() {
        return billingZip;
    }

    public void setBillingZip(String billingZip) {
        this.billingZip = billingZip;
    }

    public PaymentMethodUpdateResource cardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
        return this;
    }

    /**
     * Get cardholderName
     *
     * @return cardholderName
     **/
    public String getCardholderName() {
        return cardholderName;
    }

    public void setCardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
    }

    public String getCitTransactionId() {
        return citTransactionId;
    }

    public void setCitTransactionId(String citTransactionId) {
        this.citTransactionId = citTransactionId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(paymentMethodName, paymentChargeType, expirationDate, billingZip, cardholderName, citTransactionId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PaymentMethodUpdateResource paymentMethodUpdate = (PaymentMethodUpdateResource) o;
        return Objects.equals(this.paymentMethodName, paymentMethodUpdate.paymentMethodName) &&
                Objects.equals(this.paymentChargeType, paymentMethodUpdate.paymentChargeType) &&
                Objects.equals(this.expirationDate, paymentMethodUpdate.expirationDate) &&
                Objects.equals(this.billingZip, paymentMethodUpdate.billingZip) &&
                Objects.equals(this.cardholderName, paymentMethodUpdate.cardholderName) &&
                Objects.equals(this.citTransactionId, paymentMethodUpdate.citTransactionId);
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
