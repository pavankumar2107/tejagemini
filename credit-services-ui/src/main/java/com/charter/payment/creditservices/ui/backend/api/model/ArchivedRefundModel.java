package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundMethod;
import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundReasonCode;
import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundRequestType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentExceptionsStatus;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.RefundRequestResource;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Refund
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ArchivedRefundModel extends PaymentExceptionModel {
    private String refundRequestId;
    private String transactionId;

    private BasicUserModel createdBy;

    @JsonProperty("timestamp")
    private Instant timestamp;

    @JsonProperty("refundPayment")
    private PaymentInfoModel refundPayment;

    @JsonProperty("requestType")
    private RefundRequestType requestType;

    @JsonProperty("refundMethod")
    private RefundMethod refundMethod;

    @JsonProperty("reasonCode")
    private String reasonCode;

    @JsonProperty("status")
    private PaymentExceptionsStatus status;

    @JsonProperty("submittedBy")
    private BasicUserModel submittedBy;

    @JsonProperty("notes")
    private String notes;
    private BasicUserModel approver;
    private BasicUserModel assignedTo;
    private List<RefundExceptionModel> exceptions;

    @JsonProperty("rejections")
    private List<RefundRejectionModel> rejections;

    private List<RefundAttemptModel> refundAttempts;

    @JsonProperty("originalLine")
    private String originalLine = null;

    @JsonProperty("lineNumber")
    private Integer lineNumber = null;

    @JsonProperty("paymentType")
    private String paymentType = null;

    @JsonProperty("targetBillingAccountNumber")
    private String targetBillingAccountNumber = null;

    @JsonProperty("targetDivisionId")
    private String targetDivisionId = null;

}
