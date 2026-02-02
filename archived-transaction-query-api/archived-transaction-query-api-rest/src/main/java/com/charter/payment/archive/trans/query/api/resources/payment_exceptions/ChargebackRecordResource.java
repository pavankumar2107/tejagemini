package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ChargebackRecordResource
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString
public class ChargebackRecordResource extends PaymentExceptionResource {
    @JsonProperty("chargebackId")
    private String chargebackId;

    @JsonProperty("initialSequenceNumber")
    private String initialSequenceNumber;

    @JsonProperty("chargebackFilename")
    private String chargebackFilename;

    @JsonProperty("source")
    private ChargebackSourceResource source = null;

    @JsonProperty("depositTransactionId")
    private String depositTransactionId = null;

    @JsonProperty("cardToken")
    private String token = null;

    @JsonProperty("cardType")
    private CardTypeResource cardType = null;

    @JsonProperty("reasonCode")
    private ChargebackReasonCodeResource reasonCode = null;

    @JsonProperty("chargebackDate")
    private LocalDate chargebackDate = null;

    @JsonProperty("chargebackAmount")
    private BigDecimal amount = null;

    @JsonProperty("responseDueDate")
    private LocalDate responseDueDate = null;

    @JsonProperty("originalTransDate")
    private LocalDate originalTransactionDate = null;

    @JsonProperty("originalTransAmount")
    private BigDecimal originalTransactionAmount;

    @JsonProperty("lastUpdateDate")
    private LocalDate dateLastUpdated = null;

    @JsonProperty("cycle")
    private ChargebackCycleResource cycle = null;

    @JsonProperty("sequenceNumber")
    private String sequenceNumber = null;

    @JsonProperty("merchantCategoryCode")
    private String merchantCategoryCode = "4899";

    @JsonProperty("isInquiry")
    private boolean inquiry;

    @JsonProperty("inquiryCancelled")
    private boolean inquiryCancelled;

    @JsonProperty("providerAttributes")
    Map<String, String> providerAttributes = new HashMap<>();

    @JsonProperty("vendorReasonCode")
    private String vendorReasonCode = null;

    @JsonProperty("TDNumber")
    private String tdNumber = null;

    @JsonProperty("agentName")
    private String agentName = null;

    @JsonProperty("chargebackStatus")
    private ChargebackStatusResource chargebackStatus = null;

    private List<ChargebackEventResource> chargebackEvents = null;

    private Boolean manualAllocationRequired;

    private Instant peCreatedDate;
}