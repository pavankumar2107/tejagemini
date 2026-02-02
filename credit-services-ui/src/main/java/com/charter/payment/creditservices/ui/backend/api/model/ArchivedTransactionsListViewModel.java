package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
@Data
public class ArchivedTransactionsListViewModel {
    private String transId;
    private Instant date;
    private BigDecimal amount;
    private String holderName;
    private String paymentType;
    private String lastFour;
    private String frequency;
    private String status;
    private String channel;
    private String authCode;
    private String token;
    private String pymtMethodType;
    private String exceptionStatus;
    private String providerRefTxnId;
    private String identityGuid;
    private String preferredUsername;
    private String ipAddress;
    private String deviceFingerPrint;
    private String deviceId;
    private List<CustomerIdentityModel> allocations;
    private Boolean reloadableCard;
    private Boolean prepaid;
    private Boolean refunds;
    private Boolean returns;
    private Boolean misapplied;
    private Boolean chargebacks;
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
