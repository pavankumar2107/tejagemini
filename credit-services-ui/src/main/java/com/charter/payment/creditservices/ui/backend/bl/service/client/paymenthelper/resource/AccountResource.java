package com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.resource;

import lombok.Data;

@Data
public class AccountResource {
        private String accountNumber;
        private String divisionID;
        private Long soloAccountNumber;
        private String billingSystem;
}
