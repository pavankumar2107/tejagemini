package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * Transaction
 */
@Data
public class PaymentExceptionTransactionModel {
    private TransactionModel transaction;

    private PaymentExceptionModel paymentException;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
