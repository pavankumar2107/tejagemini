package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import lombok.Data;
import lombok.ToString;

import java.util.Set;

/**
 * ChargebackRecordUpdateResource
 */
@Data
@ToString
public class ChargebackRecordUpdateResource {
    private ChargebackRepresentmentStatusResource status;

    private Set<PaymentAllocationResource> paymentAllocations;
}
