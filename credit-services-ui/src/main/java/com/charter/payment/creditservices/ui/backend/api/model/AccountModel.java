package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Data;

@Data
public class AccountModel {
    private String accountNumber;
    private String divisionID;
    private Long soloAccountNumber;
    private String billingSystem;
    private String customerName;
}
