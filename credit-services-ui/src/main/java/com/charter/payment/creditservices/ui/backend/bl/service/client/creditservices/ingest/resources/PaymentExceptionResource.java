package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

/**
 * PaymentException
 */
@Data
@Validated
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXTERNAL_PROPERTY, property = "exceptionType", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = RefundRequestResource.class, name = "RefundRequest"),
        @JsonSubTypes.Type(value = ChargebackRecordResource.class, name = "ChargebackRecord"),
        @JsonSubTypes.Type(value = ReturnRecordResource.class, name = "ReturnRecord"),
        @JsonSubTypes.Type(value = MisappliedPaymentRequestResource.class, name = "MisappliedPayment")
})
public abstract class PaymentExceptionResource {
    protected String exceptionId;

    @JsonProperty("createdAt")
    private Instant createdAt = null;

    @JsonProperty("billingAccount")
    private BillingAccountResource billingAccount = null;

    @JsonProperty("amount")
    private BigDecimal amount = null;

    @JsonProperty("channel")
    private String channel = null;

    @JsonProperty("channelTransactionId")
    private String channelTransactionId = null;

    @JsonProperty("paymentAllocations")
    private Set<PaymentAllocationResource> paymentAllocations = null;

    @JsonProperty("status")
    private PaymentExceptionStatusResource status = null;

    @JsonProperty("completedTimestamp")
    private Instant processedTimestamp = null;
    
    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
