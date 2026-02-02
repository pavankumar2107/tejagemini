package com.charter.payment.creditservices.ui.backend.api.model;

import java.util.List;
import java.util.Map;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

import lombok.Data;

@Data
public class TransactionModel {
    private PaymentModel paymentTransaction;

    private Map<String, RefundModel> refunds;
    private List<MisappliedPaymentRequestModel> misappliedPayments;

    private ArchivedPaymentExceptions hasArchivedPaymentExceptions = null;

    // the new PaymentExceptionsMapModel should slowly replace the places that refunds, chargebacks, returns and misapplied payments
    // are loosely defined in different places around the TransactionModel
    private PaymentExceptionsMapModel paymentExceptions = new PaymentExceptionsMapModel();

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
