package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Data;

@Data
public class ArchivedPaymentExceptions {
    private boolean hasChargebacks;
    private boolean hasRefunds;
    private boolean hasReturn;
    private boolean hasMisapplied;
}
