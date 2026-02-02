package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * Transaction
 */
@Data
public class ChargebackTransactionModel {
    private TransactionModel transaction;

    private CreditCardChargebackModel chargeback;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
