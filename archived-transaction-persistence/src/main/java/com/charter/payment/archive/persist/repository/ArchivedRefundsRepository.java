package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedRefundPaymentException;
import org.springframework.data.repository.Repository;

import java.util.List;


public interface ArchivedRefundsRepository extends Repository<ArchivedRefundPaymentException, String> {
    List<ArchivedRefundPaymentException> findByOriginalDepositTransactionId(String transId);

    List<ArchivedRefundPaymentException> findByOriginalDepositTransactionIdIn(List<String> transactionIds);
}
