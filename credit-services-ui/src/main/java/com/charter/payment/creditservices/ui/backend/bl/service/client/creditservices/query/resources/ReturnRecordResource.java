package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ReturnRecordResource
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ReturnRecordResource extends PaymentExceptionResource {
    @JsonProperty("returnId")
    private String returnId = null;

    @JsonProperty("returnStatus")
    private ReturnStatusResource returnStatus = null;

    @JsonProperty("returnType")
    private ReturnTypeResource returnType = null;

    @JsonProperty("depositTransactionId")
    private String originalDepositTransactionId = null;

    @JsonProperty("reasonCode")
    private String reasonCode = null;

    @JsonProperty("returnAmountDue")
    private BigDecimal returnAmountDue = null;

    @JsonProperty("feeAmountDue")
    private BigDecimal feeAmountDue = null;

    @JsonProperty("returnAmountCollected")
    private BigDecimal returnAmountCollected = null;

    @JsonProperty("feeAmountCollected")
    private BigDecimal feeAmountCollected = null;

    @JsonProperty("sequenceNumber")
    private String sequenceNumber = null;

    @JsonProperty("transactionDivisionId")
    private String transactionDivisionId = null;

    @JsonProperty("customerName")
    private String customerName;

    @JsonProperty("fundingLocation")
    private String fundingLocation;

    //Equivalent to CMRCKID from forte
    @JsonProperty("providerRefId")
    private String providerRefId;

    @JsonProperty("approved")
    private boolean approved;

    @JsonProperty("approvedBy")
    private UserResource approvedBy;

    @JsonProperty("exception")
    private boolean exception;

    @JsonProperty("notes")
    private String notes = null;

    //Advice Date from Forte
    @JsonProperty("forteReturnDate")
    private LocalDate forteReturnDate;

    //Date the bank returned the payment
    @JsonProperty("ecpReturnDate")
    private LocalDate ecpReturnDate;

    //Date of the original transaction
    @JsonProperty("originalTransactionDate")
    private LocalDate originalTransactionDate;

    private List<ReturnEventResource> returnEvents = new ArrayList();
}
