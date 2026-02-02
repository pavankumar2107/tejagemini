package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;

/**
 * When returned as part of a PaymentMethod, only billingZip, cardType, expirationDate, cardholderName, and lastFourNumbers will be populated
 */

@Validated
public class CardPaymentMethodResource extends PaymentMethodResource {
    @JsonProperty("cardType")
    private CardTypeResource cardType = null;

    @JsonProperty("expirationDate")
    private String expirationDate = null;

    @JsonProperty("cardholderName")
    private String cardholderName = null;

    @JsonProperty("billingZip")
    private String billingZip = null;

    @JsonProperty("cvvNumber")
    private String cvvNumber = null;

    @JsonProperty("cardTokenNumber")
    private String cardTokenNumber = null;

    @JsonProperty("citTransactionId")
    private String citTransactionId = null;

    @JsonProperty("enhancedProcessingType")
    private EnhancedProcessingTypeResource enhancedProcessingType = null;

    public CardPaymentMethodResource cardType(CardTypeResource cardType) {
        this.cardType = cardType;
        return this;
    }

    /**
     * Get cardType
     *
     * @return cardType
     **/
    @NotNull
    @Valid
    public CardTypeResource getCardType() {
        return cardType;
    }

    public void setCardType(CardTypeResource cardType) {
        this.cardType = cardType;
    }

    public CardPaymentMethodResource expirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
        return this;
    }

    /**
     * Format should match \"YYYY/MM\"
     *
     * @return expirationDate
     **/
    @NotNull
    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    public CardPaymentMethodResource cardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
        return this;
    }

    /**
     * Get cardholderName
     *
     * @return cardholderName
     **/
    @NotNull
    public String getCardholderName() {
        return cardholderName;
    }

    public void setCardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
    }

    public CardPaymentMethodResource billingZip(String billingZip) {
        this.billingZip = billingZip;
        return this;
    }

    /**
     * Get billingZip
     *
     * @return billingZip
     **/
    @NotNull
    public String getBillingZip() {
        return billingZip;
    }

    public void setBillingZip(String billingZip) {
        this.billingZip = billingZip;
    }

    public CardPaymentMethodResource cvvNumber(String cvvNumber) {
        this.cvvNumber = cvvNumber;
        return this;
    }

    /**
     * Encrypted cvvNumber if an encryption scheme is specified, null otherwise
     *
     * @return cvvNumber
     **/
    public String getCvvNumber() {
        return cvvNumber;
    }

    public void setCvvNumber(String cvvNumber) {
        this.cvvNumber = cvvNumber;
    }

    public CardPaymentMethodResource enhancedProcessingType(EnhancedProcessingTypeResource enhancedProcessingType) {
        this.enhancedProcessingType = enhancedProcessingType;
        return this;
    }

    /**
     * Get enhancedProcessingType
     *
     * @return enhancedProcessingType
     **/
    @Valid
    public EnhancedProcessingTypeResource getEnhancedProcessingType() {
        return enhancedProcessingType;
    }

    public void setEnhancedProcessingType(EnhancedProcessingTypeResource enhancedProcessingType) {
        this.enhancedProcessingType = enhancedProcessingType;
    }

    public String getCardTokenNumber() {
        return cardTokenNumber;
    }

    public void setCardTokenNumber(String cardTokenNumber) {
        this.cardTokenNumber = cardTokenNumber;
        if (!StringUtils.isEmpty(cardTokenNumber)) {
        	setLastFourNumbers(generateLastFour(cardTokenNumber));
        }
    }

    public CardPaymentMethodResource cardTokenNumber(String cardTokenNumber) {
        setCardTokenNumber(cardTokenNumber);
        return this;
    }

    public String getCitTransactionId() {
        return citTransactionId;
    }

    public void setCitTransactionId(String citTransactionId) {
        this.citTransactionId = citTransactionId;
    }

    public CardPaymentMethodResource citTransactionId(String citTransactionId) {
        this.citTransactionId = citTransactionId;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CardPaymentMethodResource cardPaymentMethod = (CardPaymentMethodResource) o;
        return Objects.equals(this.cardType, cardPaymentMethod.cardType) &&
                Objects.equals(this.expirationDate, cardPaymentMethod.expirationDate) &&
                Objects.equals(this.cardholderName, cardPaymentMethod.cardholderName) &&
                Objects.equals(this.billingZip, cardPaymentMethod.billingZip) &&
                Objects.equals(this.cvvNumber, cardPaymentMethod.cvvNumber) &&
                Objects.equals(this.enhancedProcessingType, cardPaymentMethod.enhancedProcessingType) &&
                super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cardType, expirationDate, cardholderName, billingZip, cvvNumber, enhancedProcessingType, cardTokenNumber, citTransactionId, super.hashCode());
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
