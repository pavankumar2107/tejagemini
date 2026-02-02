package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.domain.ArchivedRecurringTransaction;
import com.charter.payment.archive.persist.domain.SearchResult;

public interface ArchivedRecurringRepositoryCustom {
    SearchResult<ArchivedRecurringTransaction> searchRecurringArchivedTransactions(ArchivedPaymentTransactionSearch<ArchivedRecurringTransaction> searchParameters);

    SearchResult<ArchivedRecurringTransaction> findRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending);

}
