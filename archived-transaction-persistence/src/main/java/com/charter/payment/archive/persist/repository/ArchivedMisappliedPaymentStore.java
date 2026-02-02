package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedMisappliedPaymentException;
import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedPayment;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;

import java.util.List;

public interface ArchivedMisappliedPaymentStore {
    List<ArchivedMisappliedTask> fetchMisappliedPaymentsTasks(List<PaymentExceptionStatus> statuses, String userId);

    List<ArchivedMisappliedPayment> fetchArchivedMisappliedPaymentsById(String transactionId, List<String> allowedTblSources);
}
