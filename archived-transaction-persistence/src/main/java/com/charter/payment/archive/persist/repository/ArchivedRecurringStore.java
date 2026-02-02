package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.*;

public interface ArchivedRecurringStore {

    SearchResult<ArchivedRecurringTransaction> fetchRecurringTransactionList(ArchivedPaymentTransactionSearch<ArchivedRecurringTransaction> sp);

    SearchResult<ArchivedRecurringTransaction> searchRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending);

}
