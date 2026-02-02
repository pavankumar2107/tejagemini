package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.*;

public interface ArchivedFDPOTPRepositoryCustom {
    SearchResult<ArchivedFDPOTPTransaction> searchFDPOTPArchivedTransactions(ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> searchParameters);

    SearchResult<ArchivedFDPOTPTransaction> findRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending);
}