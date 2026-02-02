package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Transaction
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CreditCardChargebackModel extends PaymentExceptionModel {
    @JsonProperty("chargebackId")
    private String chargebackId;
    
    @JsonProperty("initialSequenceNumber")
    private String initialSequenceNumber;

    @JsonProperty("source")
    private ChargebackSource source;

    @JsonProperty("originalTransDate")
    private Instant originalTransDate;

    @JsonProperty("originalTransAmount")
    private BigDecimal originalTransAmount;

    @JsonProperty("cardType")
    private CCType cardType;

    @JsonProperty("cardToken")
    private String cardToken;

    @JsonProperty("vendorReasonCode")
    private String vendorReasonCode;

    @JsonProperty("isInquiry")
    private boolean isInquiry;

    @JsonProperty("sequenceNumber")
    private String sequenceNumber;

    @JsonProperty("chargebackStatus")
    private ChargebackStatus chargebackStatus;

    @JsonProperty("chargebackResult")
    private ChargebackResult chargebackResult;

    @JsonProperty("chargebackInitiatedDate")
    private LocalDate chargebackInitiatedDate;

    @JsonProperty("chargebackAmount")
    private BigDecimal chargebackAmount;

    @JsonProperty("chargebackRepresentment")
    private ChargebackRepresentmentStatus chargebackRepresentment;

    @JsonProperty("chargebackDate")
    private LocalDate chargebackDate;

    @JsonProperty("responseDueDate")
    private LocalDate responseDueDate;

    @JsonProperty("reasonCode")
    private ChargebackReasonCode reasonCode;

    @JsonProperty("events")
    private List<CreditCardChargebackEventModel> events;

    @JsonProperty("TDNumber")
    private String TDNumber;

    @JsonProperty("agentName")
    private String agentName;

    private String chargebackFilename;

    @JsonProperty("providerSpecificAttributes")
    private Map<String, String> providerSpecificAttributes = new HashMap<>();

    private Boolean manualAllocationRequired;
}
