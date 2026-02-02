package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackCycle;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackReasonCode;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackSource;
import com.charter.payment.creditservices.ui.backend.api.model.constants.NewChargebackRecordCCType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat.Shape;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * NewChargebackRecordModel
 */
@Data
public class NewChargebackRecordModel {
    @JsonProperty("source")
    private ChargebackSource source = null;

    @JsonProperty("depositTransactionId")
    private String depositTransactionId = null;

    @JsonProperty("cardToken")
    private String token = null;

    @JsonProperty("cardType")
    private NewChargebackRecordCCType cardType = null;

    @JsonProperty("reasonCode")
    private ChargebackReasonCode reasonCode = null;

    @JsonProperty("chargebackDate")
    @JsonFormat(pattern = "M/d/yyyy")
    private LocalDate chargebackDate = null;

    @JsonProperty("chargebackAmount")
    @JsonFormat(shape = Shape.STRING)
    private BigDecimal amount = null;

    @JsonProperty("responseDueDate")
    @JsonFormat(shape = Shape.STRING, pattern = "M/d/yyyy")
    private LocalDate responseDueDate = null;

    @JsonProperty("originalTransDate")
    @JsonFormat(shape = Shape.STRING, pattern = "M/d/yyyy")
    private LocalDate originalTransactionDate = null;

    @JsonProperty("originalTransAmount")
    @JsonFormat(shape = Shape.STRING)
    private BigDecimal originalTransactionAmount;

    @JsonProperty("lastUpdateDate")
    @JsonFormat(pattern = "M/d/yyyy")
    private LocalDate dateLastUpdated = null;

    @JsonProperty("cycle")
    private ChargebackCycle cycle = null;

    @JsonProperty("sequenceNumber")
    private String sequenceNumber = null;

    @JsonProperty("merchantCategoryCode")
    private String merchantCategoryCode = "4899";

    @JsonProperty("isInquiry")
    private Boolean inquiry;

    @JsonProperty("inquiryCancelled")
    private Boolean inquiryCancelled;

    @JsonProperty("providerAttributes")
    Map<String, String> providerAttributes = new HashMap<>();

    @JsonProperty("vendorReasonCode")
    private String vendorReasonCode = null;

    @JsonProperty("TDNumber")
    private String tdNumber = null;

    @JsonProperty("agentName")
    private String agentName = null;

    @JsonProperty("originalLine")
    private String originalLine = null;
}
