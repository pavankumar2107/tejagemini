package com.charter.payment.creditservices.ui.backend.api.model.constants;

import java.util.Arrays;
import java.util.List;

public enum ReversalStatus {
    PENDING, // Persisted, not yet sent
    PENDING_APPROVAL, // Awaiting supervisor approval
    APPROVED, // Approved by supervisor
    REJECTED, // Rejected by supervisor
    SUBMITTED, // Submitted to Biller
    COMPLETE; // Acknowledged by Biller

    public static List<ReversalStatus> incompleteStatuses() {
        return Arrays.asList(PENDING, PENDING_APPROVAL, SUBMITTED);
    }

    public static List<ReversalStatus> terminalStatuses() {
        return Arrays.asList(REJECTED, COMPLETE);
    }
}