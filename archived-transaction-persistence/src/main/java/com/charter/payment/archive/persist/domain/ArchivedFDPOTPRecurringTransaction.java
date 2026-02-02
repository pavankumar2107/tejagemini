package com.charter.payment.archive.persist.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * These are the same fields as ArchiveRecurringTransaction, except that status was added for FDP/OTP support
 */

@Data
public class ArchivedFDPOTPRecurringTransaction {
    // used for sorting purposes since items can get out of order after the data is split into their respective types
    long internal_id;

    private String transactionId;

    private String providerRefTransactionId;

    private String sourceId;

    private String source;

    private String postingStatus;

    private String status;

    private String preProcessError;

    private String responseCode;

    private String providerResponseCode;

    private String reasonText;

    private Instant transactionDate; //Confirm if Instant can be used for Timestamp

    private String contentFileName;

    private String company;

    private String billingAccountNumber;

    private String divisionId;

    private String division;

    private String spcId;

    private String statementCode;

    private Long soloAccountNumber;

    private Integer spmId; //Need to confirm the name??

    private String paymentMethod;

    private String paymentType;

    private String paymentMethodType;

    private String firstSix;

    private String lastFour;

    private String expiryMonth;

    private String expiryYear;

    private String holderName;

    private BigDecimal amount;

    private Instant receiptTimestamp;

    private Instant processedTimestamp; //Confirm if Instant can be used for Timestamp

    private Long level2Id; // Need to confirm this name & data type?

    private Long level3Id; //Need to confirm this name & data type?

    private Boolean isPrePaid = false;

    private Boolean isReloadableCard = false;

    private Boolean isPinlessDebit = false;

    private String enhancedProcessing;

    private Boolean hasReturn;

    private Boolean hasChargebacks;

    private Boolean hasRefunds;

    private Boolean hasMisapplied;

    private LocalDate createdDate;

    private LocalDate modifiedDate;

    private String accountNumberSpcDivisionId;

    private String oldAccountNumber;

    private String oldSpcDivisionId;

    private Long oldAccountId;

    private LocalDate accountNumberChangeDate;

    private String token;

    private String accountNumber;

    private String routingNumber;

    private Long paymentAllocationId;

    private String channel;

    private String avsResponseCode;

    private String cvvResponseCode;

    private String originDeviceid;

    private String ipaddress;

    private String devicefingerprint;

    private String preferredusername;

    private String identityguid;
}