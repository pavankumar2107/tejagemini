package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
@Validated
@Data
public class PaymentTransactionListViewResource {
    @JsonProperty("transId")
    private String transId;
    @JsonProperty("receiptTimestamp")
    private Instant date;
    @JsonProperty("amount")
    private BigDecimal amount;
    private String holderName;
    @JsonProperty("pymtMethod")
    private String paymentType;
    @JsonProperty("lastFour")
    private String lastFour;
    @JsonProperty("pymtType")
    private String frequency;
    @JsonProperty("status")
    private String status;
    @JsonProperty("channel")
    private String channel;
    @JsonProperty("allocAccountNum")
    private String allocAccountNum;
    @JsonProperty("allocSpcDvsnId")
    private String allocSpcDvsnId;
    @JsonProperty("providerRefTxnId")
    private String providerRefTxnId;
    private String authCode;
    private String token;
    private String pymtMethodType;
    private String exceptionStatus;
    private String identityGuid;
    private String preferredUsername;
    private String ipAddress;
    private String deviceFingerPrint;
    private String deviceId;
    private String billerInstanceId;
    private Boolean reloadableCard;
    private Boolean prepaid;
    private List<CustomerIdentityResource> allocations;
    private Boolean misapplied;
    private Boolean returns;
    private Boolean refund;
    private Boolean chargeback;
    private Boolean purgeFlag;
    private Boolean refundableFlag;
    private Boolean priorReturnFlag;
    private Boolean chargebackInProgress;
    private Boolean hasActiveRefundException;
    private Boolean hasRefundException;
    private Long incompleteMisappliedCount;
    private Long nonMisappliedCount;
    private String billerInstance;
    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
