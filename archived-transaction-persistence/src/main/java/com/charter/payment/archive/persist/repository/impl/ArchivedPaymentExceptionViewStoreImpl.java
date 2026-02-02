package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import com.charter.payment.archive.persist.domain.views.*;
import com.charter.payment.archive.persist.repository.ArchivedChargebackTransactionCustomRepository;
import com.charter.payment.archive.persist.domain.views.ArchivedReturnedTransaction;
import com.charter.payment.archive.persist.repository.ArchivedChargebackTransactionCustomRepository;
import com.charter.payment.archive.persist.repository.ArchivedRefundTransactionCustomRepository;
import com.charter.payment.archive.persist.repository.ArchivedMisappliedPaymentStore;
import com.charter.payment.archive.persist.repository.ArchivedPaymentExceptionViewStore;
import com.charter.payment.archive.persist.repository.ArchivedReturnedTransactionCustomRepository;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ArchivedPaymentExceptionViewStoreImpl implements ArchivedPaymentExceptionViewStore {

    private final ArchivedRefundTransactionCustomRepository archivedRefundTransactionCustomRepository;
    private final ArchivedMisappliedPaymentStore archivedMisappliedPaymentStore;
    private final ArchivedChargebackTransactionCustomRepository archivedChargebackTransactionCustomRepository;
    private final ArchivedReturnedTransactionCustomRepository archivedReturnedTransactionCustomRepository;


    public ArchivedPaymentExceptionViewStoreImpl(ArchivedRefundTransactionCustomRepository archivedRefundTransactionCustomRepository,
                                                 ArchivedMisappliedPaymentStore archivedMisappliedPaymentStore,
                                                 ArchivedChargebackTransactionCustomRepository archivedChargebackTransactionCustomRepository,
                                                 ArchivedReturnedTransactionCustomRepository archivedReturnedTransactionCustomRepository) {
        this.archivedRefundTransactionCustomRepository = archivedRefundTransactionCustomRepository;
        this.archivedMisappliedPaymentStore = archivedMisappliedPaymentStore;
        this.archivedChargebackTransactionCustomRepository = archivedChargebackTransactionCustomRepository;
        this.archivedReturnedTransactionCustomRepository = archivedReturnedTransactionCustomRepository;
    }

    @Override
    public List<ArchivedRefundTransaction> findRefundTransactions(String originalTransactionId, List<String> allowedTblSources) {
        return archivedRefundTransactionCustomRepository.fetchRefundTransactions(originalTransactionId, allowedTblSources);
    }

    @Override
    public List<ArchivedRefundLog> findRefundLogsForTransaction(String originalTransactionId, List<String> allowedTblSources) {
        return archivedRefundTransactionCustomRepository.fetchRefundLogsForTransaction(originalTransactionId, allowedTblSources);
    }

    @Override
    public List<ArchivedReturnedTransaction> findReturnedTransaction(String transactionId, List<String> allowedTblSources) {
        return archivedReturnedTransactionCustomRepository.fetchReturnedTransactions(transactionId, allowedTblSources);
    }

    @Override
    public List<ArchivedMisappliedPayment> fetchArchivedMisappliedPayments(String transactionId, List<String> allowedTblSources) {
        return archivedMisappliedPaymentStore.fetchArchivedMisappliedPaymentsById(transactionId, allowedTblSources);
    }

    @Override
    public List<ArchivedChargeback> fetchArchivedChargebacks(String transactionId, List<String> tblSources) {
        return archivedChargebackTransactionCustomRepository.fetchChargebackTransactions(transactionId, tblSources);
    }

    @Override
    public List<ArchivedRefundTask> fetchRefundTasks(RefundTaskSearchParams refundTaskParams, RefundTaskSearchType searchType) {
        return archivedRefundTransactionCustomRepository.fetchRefundTasks(refundTaskParams, searchType);
    }
}
