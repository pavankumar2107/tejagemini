package com.charter.payment.creditservices.ui.backend.api.model.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.AllocationModel;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ReversalStatus;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ReversalAllocationModel extends AllocationModel {
    private ReversalStatus reversalStatus;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
