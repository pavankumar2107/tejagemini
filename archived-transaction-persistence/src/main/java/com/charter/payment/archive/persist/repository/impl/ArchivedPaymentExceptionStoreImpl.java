package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;
import com.charter.payment.archive.persist.repository.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ArchivedPaymentExceptionStoreImpl implements ArchivedPaymentExceptionStore {

    private final ArchivedRefundsRepository archivedRefundsRepository;

    private final ArchivedReturnsRepository archivedReturnsRepository;

    private final ArchivedChargebacksRepository archivedChargebacksRepository;

    private final ArchivedMisappliedPaymentsRepository archivedMisappliedPaymentsRepository;

    private final ArchivedMisappliedPaymentStore archivedMisappliedPaymentStore;

    public ArchivedPaymentExceptionStoreImpl(ArchivedRefundsRepository archivedRefundsRepository, ArchivedReturnsRepository archivedReturnsRepository, ArchivedChargebacksRepository archivedChargeBacksRepository, ArchivedChargebacksRepository archivedChargebacksRepository, ArchivedMisappliedPaymentsRepository archivedMisappliedPaymentsRepository, ArchivedMisappliedPaymentStore archivedMisappliedPaymentStore) {
        this.archivedRefundsRepository = archivedRefundsRepository;
        this.archivedReturnsRepository = archivedReturnsRepository;
        this.archivedChargebacksRepository = archivedChargebacksRepository;
        this.archivedMisappliedPaymentsRepository = archivedMisappliedPaymentsRepository;
        this.archivedMisappliedPaymentStore = archivedMisappliedPaymentStore;
    }

    @Override
    public List<ArchivedRefundPaymentException> fetchArchivedRefunds(String transactionId)
    {
        return archivedRefundsRepository.findByOriginalDepositTransactionId(transactionId);
    }

    @Override
    public ArchivedReturnPaymentException fetchArchivedReturn(String transactionId)
    {
        return archivedReturnsRepository.findFirstByTransactionId(transactionId);
    }

    @Override
    public List<ArchivedChargebackPaymentException> fetchArchivedChargebacks(String transactionId)
    {
        return archivedChargebacksRepository.findByTransactionId(transactionId);
    }

    @Override
    public List<ArchivedMisappliedPaymentException> fetchArchivedMisappliedPayments(String transactionId) {
        return archivedMisappliedPaymentsRepository.findByTransactionId(transactionId);
    }

    @Override
    public List<ArchivedRefundPaymentException> findRefundsByOriginalDepositTransactionIdIn(List<String> transactionIds) {
        return archivedRefundsRepository.findByOriginalDepositTransactionIdIn(transactionIds);
    }

    @Override
    public List<ArchivedReturnPaymentException> findReturnsByOriginalDepositTransactionIdIn(List<String> transactionIds) {
        return archivedReturnsRepository.findByTransactionIdIn(transactionIds);
    }

    @Override
    public List<ArchivedChargebackPaymentException> findChargebacksByOriginalDepositTransactionIdIn(List<String> transactionIds) {
        return archivedChargebacksRepository.findByTransactionIdIn(transactionIds);
    }

    @Override
    public List<ArchivedMisappliedPaymentException> findMisappliedPaymentsByOriginalDepositTransactionIdIn(List<String> transactionIds) {
        return archivedMisappliedPaymentsRepository.findByTransactionIdIn(transactionIds);
    }

    @Override
    public List<ArchivedMisappliedTask> findMisappliedPaymentsTasks(List<PaymentExceptionStatus> statuses, String userId) {
        return archivedMisappliedPaymentStore.fetchMisappliedPaymentsTasks(statuses,userId);
    }
}
