package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import lombok.Data;

import java.util.Set;

/**
 * ChargebackRecordUpdateResource
 */
@Data
public class ChargebackRecordUpdateResource {
    private ChargebackStatusResource status;

    private Set<PaymentAllocationResource> paymentAllocations;
    
    private UserResource updatedBy;
}
