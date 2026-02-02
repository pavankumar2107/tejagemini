package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackEventType;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * CreditCardChargebackEvent
 */
@Data
public class CreditCardChargebackEventModel {
    private String chargebackEventId;
    private String chargebackFileId;
    private ChargebackEventType chargebackEventType;
    private Instant chargebackEventTimestamp;
    private BigDecimal amount;

    private BasicUserModel updatedBy;
    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
