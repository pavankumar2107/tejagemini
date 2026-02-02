package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;

import java.util.List;

public interface ArchivedPaymentExceptionStore {

    List<ArchivedRefundPaymentException> fetchArchivedRefunds(String transactionId);

    ArchivedReturnPaymentException fetchArchivedReturn(String transactionId);

    List<ArchivedChargebackPaymentException> fetchArchivedChargebacks(String transactionId);

    List<ArchivedMisappliedPaymentException> fetchArchivedMisappliedPayments(String transactionId);

    List<ArchivedRefundPaymentException> findRefundsByOriginalDepositTransactionIdIn(List<String> transactionIds);

    List<ArchivedReturnPaymentException> findReturnsByOriginalDepositTransactionIdIn(List<String> transactionIds);

    List<ArchivedChargebackPaymentException> findChargebacksByOriginalDepositTransactionIdIn(List<String> transactionIds);

    List<ArchivedMisappliedPaymentException> findMisappliedPaymentsByOriginalDepositTransactionIdIn(List<String> transactionIds);

    List<ArchivedMisappliedTask> findMisappliedPaymentsTasks(List<PaymentExceptionStatus> statuses, String userId);

}
