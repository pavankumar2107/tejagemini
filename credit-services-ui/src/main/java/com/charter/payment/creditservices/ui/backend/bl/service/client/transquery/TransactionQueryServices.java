package com.charter.payment.creditservices.ui.backend.bl.service.client.transquery;

import com.charter.payment.creditservices.ui.backend.api.model.APIResponseContainerModel;
import com.charter.payment.creditservices.ui.backend.api.model.TransactionModel;
import com.charter.payment.creditservices.ui.backend.api.model.TransactionSearchParamsModel;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;

import java.util.List;

public interface TransactionQueryServices {
    // TODO: javadoc
    APIResponseContainerModel<List<TransactionModel>> retrieveTransactions(TransactionSearchParamsModel searchParams, Integer page, Integer pageSize);
    TransactionModel retrieveTransaction(String transactionId);
    List<TransactionModel> retrieveTransactions(List<String> transactionIds);
    TransactionModel retrieveTransactionByRefundTransId(String refundTransactionId);
    TransactionModel retrieveTransactionByProviderRefTransId(String providerRefTransactionId);
    TransactionModel retrieveTransactionByAuthId(String authId);
    APIResponseContainerModel<List<TransactionModel>> retrieveRelatedPayments(String cardToken, String accountNumber, String routingNumber);

    String getStateAbbreviationByTransactionId(String transactionId);
}
