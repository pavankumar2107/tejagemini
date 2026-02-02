package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * RefundRequest
 */
@Data
public class RefundRequestUpdateResource {
    @JsonProperty("refundRequestId")
    private String refundRequestId = null;

    @JsonProperty("billingAccount")
    private BillingAccountResource billingAccount = null;

    @JsonProperty("amount")
    private BigDecimal amount = null;

    @JsonProperty("orderNumber")
    private String orderNumber = null;

    @JsonProperty("channel")
    private String channel = null;

    @JsonProperty("channelTransactionId")
    private String channelTransactionId = null;

    @JsonProperty("status")
    private PaymentExceptionStatusResource status = null;

    @JsonProperty("initialRefundMethod")
    private RefundMethodResource initialRefundMethod = null;

    @JsonProperty("refundType")
    private RefundTypeResource refundType = null;

    @JsonProperty("paymentMethod")
    private PaymentMethodResource paymentMethod = null;

    @JsonProperty("assignedTo")
    private UserResource assignedTo = null;

    @JsonProperty("approvedBy")
    private UserResource approvedBy = null;

    @JsonProperty("approvalTimestamp")
    private Instant approvalTimestamp = null;

    @JsonProperty("completedTimestamp")
    private Instant processedTimestamp = null;

    @JsonProperty("handledExternally")
    private Boolean handledExternally = null;

    @JsonProperty("resolved")
    private Boolean resolved = null;

    @JsonProperty("notes")
    private String notes = null;

    @JsonProperty("refundReasonCode")
    private RefundReasonResource refundReason = null;

    @JsonProperty("refundRequestType")
    private String refundRequestType = null;

    @JsonProperty("paymentAllocations")
    private List<PaymentAllocationResource> paymentAllocations = null;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
