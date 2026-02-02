package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedRecurringTransaction;

import java.util.List;

public interface ArchivedRecurringTransactionRepositoryCustom {

    List<ArchivedRecurringTransaction> findById(String transactionId);
}
