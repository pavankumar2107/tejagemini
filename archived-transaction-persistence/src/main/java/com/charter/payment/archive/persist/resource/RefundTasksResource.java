package com.charter.payment.archive.persist.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@ToString
public class RefundTasksResource {

    @JsonProperty("originalDepositTransId")
    private String originalDepositTransId;

    @JsonProperty("refundTransId")
    private String refundTransId;

    @JsonProperty("spectrumCoreDivisionId")
    private String spectrumCoreDivisionId;

    @JsonProperty("billingAccountNumber")
    private String billingAccountNumber;

    @JsonProperty("spsTblSource")
    private String spsTblSource;

    @JsonProperty("createdAt")
    private Instant createdAt;

    @JsonProperty("depositAmount")
    private BigDecimal depositAmount;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("status")
    private String status;

    @JsonProperty("userId")
    private String userId;

    @JsonProperty("assignedTo")
    private String assignedTo;

    @JsonProperty("approvedBy")
    private String approvedBy;

    @JsonProperty("reversalAmount")
    private BigDecimal reversalAmount;

    @JsonProperty("reversalStatus")
    private String reversalStatus;

    @JsonProperty("approvalTimestamp")
    private String approvalTimestamp;

    @JsonProperty("approvedById")
    private String approvedById;

    @JsonProperty("resolved")
    private Boolean resolved;

    @JsonProperty("refundRequestId")
    private String refundRequestId;

    @JsonProperty("depositDate")
    private LocalDate depositDate;

    @JsonProperty("refundReason")
    private String refundReason;

    @JsonProperty("notes")
    private String notes;

    @JsonProperty("reversalType")
    private String reversalType;

    @JsonProperty("reversalId")
    private String reversalId;

    @JsonProperty("reversalNotes")
    private String reversalNotes;

    @JsonProperty("billerInstance")
    private String billerInstance;

    @JsonProperty("refundAttemptStatus")
    private String refundAttemptStatus;

    @JsonProperty("purgeFlag")
    private Boolean purgeFlag;

    @JsonProperty("handledExternally")
    private Boolean handledExternally;

    @JsonProperty("providerRefTxnId")
    private String providerRefTxnId;

    @JsonProperty("origDepositDate")
    private Instant origDepositDate;

    @JsonProperty("exceptionFailureReasonMessage")
    private String exceptionFailureReasonMessage;

    private List<AllocationModel> allocations;
}