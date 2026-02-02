package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.domain.views.ArchivedTransaction;

import java.util.List;

public interface ArchivedTransactionViewCustomRepository {
    List<ArchivedTransaction> fetchTransactions(ArchivedPaymentTransactionSearch<ArchivedTransaction> sp);

}
