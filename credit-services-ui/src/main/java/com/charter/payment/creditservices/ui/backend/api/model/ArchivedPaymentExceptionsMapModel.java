package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Data;

import java.util.List;

@Data
public class ArchivedPaymentExceptionsMapModel {
    private List<ArchivedRefundModel> refunds = null;
    private List<CreditCardChargebackModel> chargebacks = null;
    private List<ElectronicFundsTransferReturnModel> returns = null;
    private List<MisappliedPaymentRequestModel> misappliedPayments = null;

    // default the counts to null so the frontend can determine if the amount is genuinely zero or if the transaction wasn't fully qualified
    private Integer totalPaymentExceptions = null;
    private Integer totalNonMisappliedPaymentExceptions = null;
}
