package com.charter.payment.archive.persist.domain;

import java.util.Arrays;
import java.util.List;

// FIXME : Move onto RefundRequests only

/**
 * PaymentExceptionStatus
 */
public enum PaymentExceptionStatus {
    PENDING,
    PENDING_APPROVAL,
    APPROVED,
    REJECTED,
    SUBMITTED,
    COMPLETE,
    COMPLETED_EXTERNALLY,
    CANCELLED,
    COMPLETE_ERROR,
    EXCEPTION;

    public static List<PaymentExceptionStatus> incompleteStatuses() {
        return Arrays.asList(PENDING, PENDING_APPROVAL, APPROVED, SUBMITTED, EXCEPTION);
    }

    public static List<PaymentExceptionStatus> completeStatuses() {
        return Arrays.asList(COMPLETE, COMPLETED_EXTERNALLY, REJECTED, CANCELLED, COMPLETE_ERROR);
    }

    public static List<PaymentExceptionStatus> refundCompleteStatuses(){
        return  Arrays.asList(COMPLETE, COMPLETED_EXTERNALLY, REJECTED, CANCELLED, COMPLETE_ERROR, EXCEPTION);
    }
}
