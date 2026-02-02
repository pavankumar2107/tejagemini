package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;

/**
 * When returned as part of a PaymentMethod, only billingZip, accountType, accountHolderName, and lastFourNumbers will be populated
 */

@Validated
public class EFTPaymentMethodResource extends PaymentMethodResource {
    @JsonProperty("accountHolderName")
    private String accountHolderName = null;

    @JsonProperty("routingNumber")
    private String routingNumber = null;

    @JsonProperty("accountNumber")
    private String accountNumber = null;

    @JsonProperty("accountType")
    private EFTAccountTypeResource accountType = null;

    @JsonProperty("billingZip")
    private String billingZip = null;

    public EFTPaymentMethodResource accountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
        return this;
    }

    /**
     * Get accountHolderName
     *
     * @return accountHolderName
     **/
    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public EFTPaymentMethodResource routingNumber(String routingNumber) {
        this.routingNumber = routingNumber;
        return this;
    }

    /**
     * Full value should be provided.
     *
     * @return routingNumber
     **/
    @NotNull
    public String getRoutingNumber() {
        return routingNumber;
    }

    public void setRoutingNumber(String routingNumber) {
        this.routingNumber = routingNumber;
    }

    public EFTPaymentMethodResource accountNumber(String accountNumber) {
        setAccountNumber(accountNumber);
        return this;
    }

    /**
     * Full value should be provided. Last four will be returned in lastFourNumbers property.
     *
     * @return accountNumber
     **/
    @NotNull
    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
        if (!StringUtils.isEmpty(accountNumber)) {
        	setLastFourNumbers(generateLastFour(accountNumber));
        }
    }

    public EFTPaymentMethodResource accountType(EFTAccountTypeResource accountType) {
        this.accountType = accountType;
        return this;
    }

    /**
     * Get accountType
     *
     * @return accountType
     **/
    @NotNull
    @Valid
    public EFTAccountTypeResource getAccountType() {
        return accountType;
    }

    public void setAccountType(EFTAccountTypeResource accountType) {
        this.accountType = accountType;
    }

    public EFTPaymentMethodResource billingZip(String billingZip) {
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

    @Override
    public int hashCode() {
        return Objects.hash(accountHolderName, routingNumber, accountNumber, accountType, billingZip, super.hashCode());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        EFTPaymentMethodResource efTPaymentMethod = (EFTPaymentMethodResource) o;
        return Objects.equals(this.accountHolderName, efTPaymentMethod.accountHolderName) &&
                Objects.equals(this.routingNumber, efTPaymentMethod.routingNumber) &&
                Objects.equals(this.accountNumber, efTPaymentMethod.accountNumber) &&
                Objects.equals(this.accountType, efTPaymentMethod.accountType) &&
                Objects.equals(this.billingZip, efTPaymentMethod.billingZip) &&
                super.equals(o);
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
