package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.RestrictionReason;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class RestrictionModel {
    private String restrictionId = null;
    private CustomerIdentityModel customerIdentity = null;
    private PaymentMethodType type = null;
    private RestrictionReason reason = null;
    private LocalDate startDate = null;
    private LocalDate endDate = null;
    private Boolean active = null;
    private List<RestrictionEvent> events = null;
}
