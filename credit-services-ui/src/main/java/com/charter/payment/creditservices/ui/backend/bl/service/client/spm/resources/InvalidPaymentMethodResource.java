package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;

import static org.springframework.util.ObjectUtils.nullSafeEquals;

/**
 * InvalidPaymentMethodResource
 * EPS-4628: Use SPM invalidate endpoint
 */
public class InvalidPaymentMethodResource {
    @JsonProperty("spmId")
    private String spmId;
    @JsonProperty("invalidReason")
    private InvalidReasonResource invalidReason;

    public String getSpmId() {
        return spmId;
    }

    public void setSpmId(String spmId) {
        this.spmId = spmId;
    }

    public InvalidReasonResource getInvalidReason() {
        return invalidReason;
    }

    public void setInvalidReason(InvalidReasonResource invalidReason) {
        this.invalidReason = invalidReason;
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }

        if (that == null || this.getClass() != that.getClass()) {
            return false;
        }

        return nullSafeEquals(this.spmId, ((InvalidPaymentMethodResource) that).spmId) &&
                nullSafeEquals(this.invalidReason, ((InvalidPaymentMethodResource) that).invalidReason);
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
