package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ArchivedTransactionModel {
    private PaymentModel paymentTransaction;

    private List<ArchivedRefundModel> refunds;

    // As the front end needs refunds in a map rather than the above as is in archived adding new variable.
    private Map<String, ArchivedRefundModel> refundsByRefundRequestId;

    private List<MisappliedPaymentRequestModel> misappliedPayments;

    private List<CreditCardChargebackModel> chargebacks;

    private ElectronicFundsTransferReturnModel returns;

    private ArchivedPaymentExceptions hasArchivedPaymentExceptions = null;

    // the new PaymentExceptionsMapModel should slowly replace the places that refunds, chargebacks, returns and misapplied payments
    // are loosely defined in different places around the TransactionModel
    private ArchivedPaymentExceptionsMapModel paymentExceptions = new ArchivedPaymentExceptionsMapModel();

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}