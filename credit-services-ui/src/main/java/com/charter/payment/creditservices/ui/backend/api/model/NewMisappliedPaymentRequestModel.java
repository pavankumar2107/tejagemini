package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.validator.NewMisappliedPaymentRequestConstraint;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import java.util.Set;

import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
public class NewMisappliedPaymentRequestModel {
    private String originalDepositId;
    private Set<AllocationModel> paymentAllocations;
    private BasicUserModel createdBy;
    private boolean needsApproval;
    private String tmsTicketNumber;

    @NewMisappliedPaymentRequestConstraint
    private String comment;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
