package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.PaymentAllocationResource;
import lombok.Data;

import java.util.Set;

/**
 * ChargebackRecordUpdateResource
 */
@Data
public class ChargebackRecordUpdateResource {
    private ChargebackRepresentmentStatusResource status;

    private Set<PaymentAllocationResource> paymentAllocations;
}
