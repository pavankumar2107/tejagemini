package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;

/**
 * Indicates whether or not a stored payment method is the default payment method for a charge type and billing account.  The forAccount element should be specified when the request header only contains solo-customer-id (no billing account).
 */

@Validated
public class PaymentChargeTypeResource {
    @JsonProperty("type")
    private ChargeTypeResource type = null;

    @JsonProperty("forAccount")
    private AccountResource forAccount = null;

    public PaymentChargeTypeResource type(ChargeTypeResource type) {
        this.type = type;
        return this;
    }

    /**
     * Get type
     *
     * @return type
     **/
    @NotNull
    @Valid
    public ChargeTypeResource getType() {
        return type;
    }

    public void setType(ChargeTypeResource type) {
        this.type = type;
    }

    public PaymentChargeTypeResource forAccount(AccountResource forAccount) {
        this.forAccount = forAccount;
        return this;
    }

    /**
     * Get forAccount
     *
     * @return forAccount
     **/
    @Valid
    public AccountResource getForAccount() {
        return forAccount;
    }

    public void setForAccount(AccountResource forAccount) {
        this.forAccount = forAccount;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, forAccount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PaymentChargeTypeResource paymentChargeType = (PaymentChargeTypeResource) o;
        return Objects.equals(this.type, paymentChargeType.type) &&
                Objects.equals(this.forAccount, paymentChargeType.forAccount);
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
