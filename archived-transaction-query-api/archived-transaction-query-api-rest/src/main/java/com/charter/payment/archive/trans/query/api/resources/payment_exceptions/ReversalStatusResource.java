package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

/**
 * ReversalStatusResource
 */
public enum ReversalStatusResource {
    PENDING, // Persisted, not yet sent
    PENDING_APPROVAL, // Awaiting supervisor approval
    APPROVED, // Approved by supervisor
    REJECTED, // Rejected by supervisor
    SUBMITTED, // Submitted to Biller
    COMPLETE; // Acknowledged by Biller
}
