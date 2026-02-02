package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.domain.SearchResult;

public interface ArchivedPaymentRepositoryCustom<T> {
    SearchResult<T> searchArchivedTransactions(ArchivedPaymentTransactionSearch<T> searchParameters);

    SearchResult<T> findRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber);
}
