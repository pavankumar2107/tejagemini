package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * Refunds
 */
@Data
public class RefundsModel {
    @JsonProperty("refunds")
    Map<String, RefundModel> refunds = new HashMap<String, RefundModel>();

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
