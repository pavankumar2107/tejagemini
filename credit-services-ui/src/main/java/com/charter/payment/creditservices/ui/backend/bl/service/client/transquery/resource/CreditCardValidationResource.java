package com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * CreditCardValidation
 */
@Validated
public class CreditCardValidationResource extends PaymentTransactionResource {
    @JsonProperty("CITMITMessageType")
    private CITMITMessageTypeResource CITMITMessageType = null;

    @JsonProperty("CITRefId")
    private String CITRefId = null;

    @JsonProperty("providerName")
    private String providerName = null;

    @JsonProperty("billingAddress")
    private AddressResource billingAddress = null;

    @JsonProperty("billingName")
    private NameResource billingName = null;

    @JsonProperty("result")
    private CreditCardValidationResultResource result = null;

    public CreditCardValidationResource CITMITMessageType(CITMITMessageTypeResource CITMITMessageType) {
        this.CITMITMessageType = CITMITMessageType;
        return this;
    }

    /**
     * Get CITMITMessageType
     * @return CITMITMessageType
     **/

    @Valid
    public CITMITMessageTypeResource getCITMITMessageType() {
        return CITMITMessageType;
    }

    public void setCITMITMessageType(CITMITMessageTypeResource CITMITMessageType) {
        this.CITMITMessageType = CITMITMessageType;
    }

    public CreditCardValidationResource CITRefId(String CITRefId) {
        this.CITRefId = CITRefId;
        return this;
    }

    /**
     * Get CITRefId
     * @return CITRefId
     **/

    public String getCITRefId() {
        return CITRefId;
    }

    public void setCITRefId(String CITRefId) {
        this.CITRefId = CITRefId;
    }

    public CreditCardValidationResource providerName(String providerName) {
        this.providerName = providerName;
        return this;
    }

    /**
     * Get providerName
     * @return providerName
     **/

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public CreditCardValidationResource billingAddress(AddressResource billingAddress) {
        this.billingAddress = billingAddress;
        return this;
    }

    /**
     * Get billingAddress
     * @return billingAddress
     **/

    @Valid
    public AddressResource getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(AddressResource billingAddress) {
        this.billingAddress = billingAddress;
    }

    public CreditCardValidationResource billingName(NameResource billingName) {
        this.billingName = billingName;
        return this;
    }

    /**
     * Get billingName
     * @return billingName
     **/

    @Valid
    public NameResource getBillingName() {
        return billingName;
    }

    public void setBillingName(NameResource billingName) {
        this.billingName = billingName;
    }

    public CreditCardValidationResource result(CreditCardValidationResultResource result) {
        this.result = result;
        return this;
    }

    /**
     * Get result
     * @return result
     **/

    @Valid
    public CreditCardValidationResultResource getResult() {
        return result;
    }

    public void setResult(CreditCardValidationResultResource result) {
        this.result = result;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CreditCardValidationResource creditCardValidation = (CreditCardValidationResource) o;
        return Objects.equals(this.CITMITMessageType, creditCardValidation.CITMITMessageType) &&
                Objects.equals(this.CITRefId, creditCardValidation.CITRefId) &&
                Objects.equals(this.providerName, creditCardValidation.providerName) &&
                Objects.equals(this.billingAddress, creditCardValidation.billingAddress) &&
                Objects.equals(this.billingName, creditCardValidation.billingName) &&
                Objects.equals(this.result, creditCardValidation.result) &&
                super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(CITMITMessageType, CITRefId, providerName, billingAddress, billingName, result, super.hashCode());
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }

    /**
     * Convert the given object to string with each line indented by 4 spaces
     * (except the first line).
     */
    private String toIndentedString(Object o) {
        if (o == null) {
            return "null";
        }
        return o.toString().replace("\n", "\n    ");
    }
}