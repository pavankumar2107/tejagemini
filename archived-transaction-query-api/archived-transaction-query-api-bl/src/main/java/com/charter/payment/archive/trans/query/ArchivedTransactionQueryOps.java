package com.charter.payment.archive.trans.query;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;

import java.util.List;

public interface ArchivedTransactionQueryOps {

    List<ArchivedChargebackPaymentException> fetchArchivedChargebacks(String transactionId);

    List<ArchivedRefundPaymentException> fetchArchivedRefunds(String transactionId);

    ArchivedReturnPaymentException fetchArchivedReturn(String transactionId);

    List<ArchivedMisappliedPaymentException> fetchArchivedMisappliedPaymentExceptions(String transactionId);

    List<ArchivedRefundPaymentException> retrieveRefundsForResultTransactions(List<String> transactionIds);
    List<ArchivedReturnPaymentException> retrieveReturnsForResultTransactions(List<String> transactionIds);
    List<ArchivedChargebackPaymentException> retrieveChargebacksForResultTransactions(List<String> transactionIds);
    List<ArchivedMisappliedPaymentException> retrieveMisappliedPaymentsForResultTransactions(List<String> transactionIds);

    SearchResult<ArchivedFDPOTPTransaction> searchFDPOTPRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending);

    SearchResult<ArchivedRecurringTransaction> searchRecurringRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending);

    SearchResult<ArchivedFDPOTPTransaction> searchArchivedFDPOTPPaymentTransactions(ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> searchParameters);
    SearchResult<ArchivedRecurringTransaction> searchArchivedRecurringPaymentTransactions(ArchivedPaymentTransactionSearch<ArchivedRecurringTransaction> searchParameters);
    SearchResult<ArchivedFDPOTPRecurringTransaction> searchArchivedFDPOTPRecurringPaymentTransactions(ArchivedPaymentTransactionSearch<ArchivedFDPOTPRecurringTransaction> searchParameters);

    List<ArchivedMisappliedTask> fetchArchivedMisappliedPaymentsTasks(List<PaymentExceptionStatus> statuses, String userId);

}
