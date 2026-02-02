package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.domain.views.ArchivedTransaction;
import com.charter.payment.archive.persist.repository.ArchivedTransactionViewCustomRepository;
import com.charter.payment.archive.persist.repository.ArchivedTransactionsViewStore;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ArchivedTransactionsViewStoreImpl implements ArchivedTransactionsViewStore {
    private final ArchivedTransactionViewCustomRepository repository;

    public ArchivedTransactionsViewStoreImpl(ArchivedTransactionViewCustomRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ArchivedTransaction> fetchTransactions(ArchivedPaymentTransactionSearch<ArchivedTransaction> sp) {
        return repository.fetchTransactions(sp);
    }

}
