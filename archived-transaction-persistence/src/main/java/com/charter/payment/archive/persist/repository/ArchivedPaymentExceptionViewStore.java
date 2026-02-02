package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import com.charter.payment.archive.persist.domain.views.*;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;

import java.util.List;

public interface ArchivedPaymentExceptionViewStore {

        List<ArchivedRefundTransaction> findRefundTransactions(String transactionId, List<String> allowedTblSources);

        List<ArchivedRefundLog> findRefundLogsForTransaction(String transactionId, List<String> allowedTblSources);

        List<ArchivedReturnedTransaction> findReturnedTransaction(String transactionId, List<String> allowedTblSources);

        List<ArchivedMisappliedPayment> fetchArchivedMisappliedPayments(String transactionId, List<String> allowedTblSources);

        List<ArchivedChargeback> fetchArchivedChargebacks(String transactionId, List<String> tblsources);

        List<ArchivedRefundTask> fetchRefundTasks(RefundTaskSearchParams refundTaskParams, RefundTaskSearchType searchType);
}
