package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ReversalAllocationResource
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class ReversalAllocationResource extends PaymentAllocationResource {
    private ReversalStatusResource reversalStatus;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
