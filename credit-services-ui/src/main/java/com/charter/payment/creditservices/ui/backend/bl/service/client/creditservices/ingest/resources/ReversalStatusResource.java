package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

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
