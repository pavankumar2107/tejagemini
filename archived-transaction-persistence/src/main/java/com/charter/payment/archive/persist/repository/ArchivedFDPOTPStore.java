package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.*;

public interface ArchivedFDPOTPStore {

    SearchResult<ArchivedFDPOTPTransaction> fetchFDPOTPTransactionList(ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> sp);

    SearchResult<ArchivedFDPOTPTransaction> searchRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending);
}