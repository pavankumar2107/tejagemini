package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedMisappliedPaymentException;
import com.charter.payment.archive.persist.domain.ArchivedMisappliedPaymentId;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface ArchivedMisappliedPaymentsRepository extends Repository<ArchivedMisappliedPaymentException, ArchivedMisappliedPaymentId> {

    List<ArchivedMisappliedPaymentException> findByTransactionId(String transId);

    List<ArchivedMisappliedPaymentException> findByTransactionIdIn(List<String> transactionIds);
}