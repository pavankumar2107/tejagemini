package com.charter.payment.archive.trans.query;



import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.domain.views.*;
import com.charter.payment.archive.persist.domain.views.*;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;

import java.util.List;

public interface ArchivedTransactionViewQueryOps {

    List<ArchivedRefundTransaction> retrieveRefundsForTransaction(String transactionId);

    List<ArchivedRefundLog> retrieveRefundLogsForTransaction(String transactionId);

    List<ArchivedMisappliedPayment> fetchArchivedMisappliedPaymentExceptions(String transactionId);

    List<ArchivedChargeback> fetchArchivedChargebacks(String transactionId);
    
    List<ArchivedReturnedTransaction> retrieveReturnsForTransaction(String transactionId);
    List<ArchivedTransaction> searchArchivedPaymentTransactions(ArchivedPaymentTransactionSearch<ArchivedTransaction> searchParameters);

    List<ArchivedRefundTask> fetchArchivedRefundTasks(RefundTaskSearchParams searchParams, RefundTaskSearchType searchType);

    List<RefundTasksResource> consolidateRefundTasks(List<RefundTasksResource> refundTasks);
}
