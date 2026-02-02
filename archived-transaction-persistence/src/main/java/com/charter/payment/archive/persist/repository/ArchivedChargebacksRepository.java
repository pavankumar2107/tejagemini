package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedChargebackPaymentException;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface ArchivedChargebacksRepository extends Repository<ArchivedChargebackPaymentException, String> {
    List<ArchivedChargebackPaymentException> findByTransactionId(String transId);

    List<ArchivedChargebackPaymentException> findByTransactionIdIn(List<String> transactionIds);
}