package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.ReturnSourceResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.ReturnStatusResource;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * ElectronicFundsTransferReturnEvent
 */
@Data
public class ElectronicFundsTransferReturnEventModel {
    private Instant returnEventTimestamp;

    private ReturnSourceResource returnSource;

    private String returnReason;

    private ReturnStatusResource returnStatus;

    private String returnFileName;

    private BigDecimal feeAmountCollected;

    private BigDecimal returnAmountCollected;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
