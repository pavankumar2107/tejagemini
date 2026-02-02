package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;
import lombok.ToString;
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
@ToString
public abstract class PaymentExceptionResource {
    @JsonProperty("createdAt")
    private Instant createdAt = null;
    @JsonProperty("updatedAt")
    private Instant updatedAt = null;
    @JsonProperty("billingAccount")
    private BillingAccountResource billingAccount = null;

    @JsonProperty("amount")
    private BigDecimal amount = null;
    @JsonProperty("originalAmount")
    private BigDecimal originalAmount = null;

    @JsonProperty("channel")
    private String channel = null;

    @JsonProperty("channelTransactionId")
    private String channelTransactionId = null;

    @JsonProperty("status")
    private PaymentExceptionsStatusResource status = null;

    @JsonProperty("paymentAllocations")
    private Set<PaymentAllocationResource> paymentAllocations = null;
    @JsonProperty("excnId")
    private String excnId;
}
