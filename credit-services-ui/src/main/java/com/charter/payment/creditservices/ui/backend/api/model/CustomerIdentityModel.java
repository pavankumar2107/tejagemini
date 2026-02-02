package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Data;

@Data
public class CustomerIdentityModel {
    private String billingAccountNumber = null;
    private String spectrumCoreDivisionId = null;
    private Long soloAccountNumber = null;
    private String identity = null;
}
