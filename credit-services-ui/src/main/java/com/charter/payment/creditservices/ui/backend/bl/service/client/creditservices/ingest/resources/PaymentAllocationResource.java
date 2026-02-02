package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

/**
 * PaymentAllocationResource
 */
@Data
@Validated
public class PaymentAllocationResource {
    @JsonProperty("billerInstance")
    private String billerInstance = null;

    @JsonProperty("billingAccountNumber")
    private String billingAccountNumber = null;

    @JsonProperty("spectrumCoreDivisionId")
    private String spectrumCoreDivisionId = null;

    @JsonProperty("subAccountNumber")
    private String subAccountNumber;
    
    @JsonProperty("amount")
    private BigDecimal amount = null;

    @JsonProperty("reversals")
    private List<AllocationReversalResource> reversals = null;
}
