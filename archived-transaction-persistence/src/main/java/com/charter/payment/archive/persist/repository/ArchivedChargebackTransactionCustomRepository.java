package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.views.ArchivedChargeback;

import java.util.List;

public interface ArchivedChargebackTransactionCustomRepository {
    List<ArchivedChargeback> fetchChargebackTransactions(String transactionId, List<String> tblSources);
}
