package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PaymentExceptionModel {
    @JsonProperty("exceptionId")
    private String exceptionId;

    @JsonProperty("originalTransId")
    private String originalTransId;

    @JsonProperty("allocations")
    private List<AllocationModel> allocations;

    private BigDecimal amount;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
