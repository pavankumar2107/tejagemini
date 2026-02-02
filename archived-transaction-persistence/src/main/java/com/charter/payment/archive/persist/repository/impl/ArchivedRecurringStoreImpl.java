package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.domain.ArchivedRecurringTransaction;
import com.charter.payment.archive.persist.domain.SearchResult;
import com.charter.payment.archive.persist.repository.ArchivedRecurringRepository;
import com.charter.payment.archive.persist.repository.ArchivedRecurringStore;
import org.springframework.stereotype.Component;

@Component
public class ArchivedRecurringStoreImpl implements ArchivedRecurringStore {
    private final ArchivedRecurringRepository archivedRecurringRepository;

    public ArchivedRecurringStoreImpl(ArchivedRecurringRepository archivedRecurringRepository) {
        this.archivedRecurringRepository = archivedRecurringRepository;
    }

    @Override
    public SearchResult<ArchivedRecurringTransaction> fetchRecurringTransactionList(ArchivedPaymentTransactionSearch<ArchivedRecurringTransaction> sp) {
        return archivedRecurringRepository.searchRecurringArchivedTransactions(sp);
    }

    @Override
    public SearchResult<ArchivedRecurringTransaction> searchRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending) {
        return archivedRecurringRepository.findRelatedPayments(pageNumber, pageSize, spmId, token, routingNumber, accountNumber, isFailedPending);
    }
}