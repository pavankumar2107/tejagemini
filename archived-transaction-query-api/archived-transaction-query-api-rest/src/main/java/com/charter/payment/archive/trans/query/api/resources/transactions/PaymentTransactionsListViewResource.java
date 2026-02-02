package com.charter.payment.archive.trans.query.api.resources.transactions;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class PaymentTransactionsListViewResource {
   @JsonProperty("transId")
   private String transId;
   @JsonProperty("receiptTimestamp")
   private Instant date;
   @JsonProperty("amount")
   private BigDecimal amount;
   @JsonProperty("holderName")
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
   private String exceptionStatus;
   private Boolean refundableFlag;
   private Boolean priorReturnFlag;
   private Boolean chargebackInProgress;
   private Boolean hasActiveRefundException;
   private Boolean hasRefundException;
   private Long incompleteMisappliedCount;
   private Long nonMisappliedCount;
   private String billerInstance ;

}
