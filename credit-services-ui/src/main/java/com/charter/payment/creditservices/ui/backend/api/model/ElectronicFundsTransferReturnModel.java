package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ReturnStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ReturnType;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * ElectronicFundsTransferReturn
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ElectronicFundsTransferReturnModel extends PaymentExceptionModel {
    @JsonProperty("returnId")
    private String returnId;

    @JsonProperty("cpsTransId")
    private String originalDepositTransactionId;

    @JsonProperty("originalTransactionDate")
    private String originalTransactionDate;

    @JsonProperty("returnStatus")
    private ReturnStatus returnStatus = null;

    @JsonProperty("returnType")
    private ReturnType returnType = null;

    @JsonProperty("returnTimestamp")
    private Instant returnTimestamp;

    @JsonProperty("forteReturnTimestamp")
    private Instant forteReturnTimestamp;

    @JsonProperty("returnAmount")
    private BigDecimal returnAmount;

    @JsonProperty("returnAmountCollected")
    private BigDecimal returnAmountCollected;

    @JsonProperty("returnReasonCode")
    private String returnReasonCode;

    @JsonProperty("returnFee")
    private BigDecimal returnFee;

    @JsonProperty("returnFeeCollected")
    private BigDecimal returnFeeCollected;

    @JsonProperty("sequenceNumber")
    private String sequenceNumber;

    @JsonProperty("exception")
    private ElectronicFundsTransferReturnExceptionModel exception = null;

    @JsonProperty("events")
    private List<ElectronicFundsTransferReturnEventModel> returnEvents = new ArrayList();

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
