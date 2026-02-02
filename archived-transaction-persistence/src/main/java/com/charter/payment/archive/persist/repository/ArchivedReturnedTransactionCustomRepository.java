package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.views.ArchivedReturnedTransaction;

import java.util.List;

public interface ArchivedReturnedTransactionCustomRepository {
    List<ArchivedReturnedTransaction> fetchReturnedTransactions(String transactionId, List<String> allowedTblSources);
}
