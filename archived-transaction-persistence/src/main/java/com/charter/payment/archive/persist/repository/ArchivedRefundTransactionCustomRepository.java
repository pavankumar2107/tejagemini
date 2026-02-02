package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundLog;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTask;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;

import java.util.List;

public interface ArchivedRefundTransactionCustomRepository {

    List<ArchivedRefundTransaction> fetchRefundTransactions(String transactionId, List<String> allowedTblSources);

    List<ArchivedRefundLog> fetchRefundLogsForTransaction(String transactionId, List<String> allowedTblSources);

    List<ArchivedRefundTask> fetchRefundTasks(RefundTaskSearchParams refundTaskParams, RefundTaskSearchType searchType);

}
