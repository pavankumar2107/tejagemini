package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * Transaction
 */
@Data
public class MisappliedPaymentTransactionModel {
    private TransactionModel transaction;

    private MisappliedPaymentRequestModel misappliedPayment;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
