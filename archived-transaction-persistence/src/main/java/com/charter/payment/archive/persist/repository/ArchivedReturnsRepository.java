package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedReturnPaymentException;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface ArchivedReturnsRepository extends Repository<ArchivedReturnPaymentException, String> {
    ArchivedReturnPaymentException findFirstByTransactionId(String transId);

    List<ArchivedReturnPaymentException> findByTransactionIdIn(List<String> transactionIds);
}
