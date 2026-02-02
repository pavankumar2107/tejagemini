package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.repository.ArchivedFDPOTPRepository;
import com.charter.payment.archive.persist.repository.ArchivedFDPOTPStore;
import org.springframework.stereotype.Component;

@Component
public class ArchivedFDPOTPStoreImpl implements ArchivedFDPOTPStore {

    private final ArchivedFDPOTPRepository archivedFDPOTPRepository;

    public ArchivedFDPOTPStoreImpl(ArchivedFDPOTPRepository archivedFDPOTPRepository) {
        this.archivedFDPOTPRepository = archivedFDPOTPRepository;
    }

    @Override
    public SearchResult<ArchivedFDPOTPTransaction> fetchFDPOTPTransactionList(ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> sp) {
        return archivedFDPOTPRepository.searchFDPOTPArchivedTransactions(sp);
    }

    @Override
    public SearchResult<ArchivedFDPOTPTransaction> searchRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending) {
        return archivedFDPOTPRepository.findRelatedPayments(pageNumber, pageSize, spmId, token, routingNumber, accountNumber, isFailedPending);
    }
}