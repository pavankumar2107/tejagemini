package com.charter.payment.archive.persist.domain;

import lombok.*;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "T_FDP_OTP_TRANSACTIONS")
@Data
@EqualsAndHashCode(exclude = {"id"})
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ArchivedFDPOTPTransaction {
    @EmbeddedId
    private FDPOTPCompositeID fdpotpCompositeID;

    @Column(name = "PROVIDER_REF_TXN_ID", nullable = true)
    private String providerRefTransactionId; //Is trans_id the appropriate id column? There is no primary key constraint in the DB table

    @Column(name = "STATUS", nullable = true)
    private String status;

    @Column(name = "CHANNEL", nullable = true)
    private String channel;

    @Column(name = "TERMINAL_ID", nullable = true)
    private String terminalId;

    @Column(name = "AGENT_ID", nullable = true)
    private String agentId;

    @Column(name = "CHANNEL_TXN_ID", nullable = true)
    private String channelTransactionId;

    @Column(name = "EFFECTIVE_DATE", nullable = true)
    private LocalDate effectiveDate;

    @Column(name = "ACKNOWLEDGED_TIMESTAMP", nullable = true)
    private Instant acknowlegedTimestamp; //Confirm if Instant can be used for Timestamp

    @Column(name = "ORDER_NUM", nullable = true)
    private String orderNumber;

    @Column(name = "CHECK_NUM", nullable = true)
    private String checkNumber;

    @Column(name = "DEVICE_ID", nullable = true)
    private String deviceId;

    @Column(name = "LINE_ID", nullable = true)
    private String lineId;

    @Column(name = "AGENT_ASSIST", nullable = true)
    private Boolean agentAssist;

    @Column(name = "ID", nullable = true)
    private Long fdpOtpid; // THis is duplicated with Trans_ID. Changed name. Check with Sebastian??

    @Column(name = "TRANSACTION_TYPE", nullable = true)
    private String transactionType;

    @Column(name = "TRANSACTION_DIVISION", nullable = true)
    private String transactionDivision;

    @Column(name = "COMPANY", nullable = true)
    private String company;

    @Column(name = "ACCOUNT_NUM", nullable = true)
    private String billingAccountNumber;

    @Column(name = "SPC_DVSN_ID", nullable = true)
    private String divisionId;

    @Column(name = "SPC_DVSN", nullable = true)
    private String division;

    @Column(name = "SPC_ID", nullable = true)
    private String spcId;

    @Column(name = "STATEMENT_CODE", nullable = true)
    private String statementCode;

    @Column(name = "ACCOUNT_ID", nullable = true)
    private Long soloAccountNumber;

    @Column(name = "SPM_ID", nullable = true)
    private Integer spmId; //Need to confirm the name??

    @Column(name = "PYMT_METHOD", nullable = true)
    private String paymentMethod;

    @Column(name = "PYMT_TYPE", nullable = true)
    private String paymentType;

    @Column(name = "PYMT_METHOD_TYPE", nullable = true)
    private String paymentMethodType;

    @Column(name = "FIRST_SIX", nullable = true)
    private String firstSix;

    @Column(name = "LAST_FOUR", nullable = true)
    private String lastFour;

    @Column(name = "EXPIRY_MONTH", nullable = true)
    private String expiryMonth;

    @Column(name = "EXPIRY_YEAR", nullable = true)
    private String expiryYear;

    @Column(name = "HOLDERNAME", nullable = true)
    private String holderName;

    @Column(name = "AMOUNT", nullable = true, precision = 2)
    private BigDecimal amount;

    @Column(name = "RECEIPT_TIMESTAMP", nullable = true)
    private Instant receiptTimestamp;
    //private OffsetDateTime receiptTimestamp;

    @Column(name = "PROCESSED_TIMESTAMP", nullable = true)
    private Instant processedTimestamp; //Confirm if Instant can be used for Timestamp
    //private OffsetDateTime processedTimestamp;

    @Column(name = "LEVEL2_ID", nullable = true)
    private Long level2Id; // Need to confirm this name & data type?

    @Column(name = "LEVEL3_ID", nullable = true)
    private Long level3Id; //Need to confirm this name & data type?

    @Column(name = "PREPAID", nullable = true)
    private Boolean isPrePaid = false;

    @Column(name = "RELOADABLE_CARD", nullable = true)
    private Boolean isReloadableCard = false;

    @Column(name = "PINLESS_DEBIT", nullable = true)
    private Boolean isPinlessDebit = false;

    @Column(name = "ENHANCED_PROCESSING", nullable = true)
    private String enhancedProcessing;

    @Column(name = "RETURN", nullable = true)
    private Boolean hasReturn;

    @Column(name = "CHARGEBACK", nullable = true)
    private Boolean hasChargebacks;

    @Column(name = "REFUND", nullable = true)
    private Boolean hasRefunds;

    @Column(name = "MISAPPLIED", nullable=true)
    private Boolean hasMisapplied;

    @Column(name = "R_CREATED_DATE", nullable = true)
    private LocalDate createdDate;

    @Column(name = "R_MODIFIED_DATE", nullable = true)
    private LocalDate modifiedDate;

    @Column(name = "ACCOUNT_NUM_SPC_DVSN_ID", nullable = true)
    private String accountNumberSpcDivisionId;

    @Column(name = "OLD_ACCOUNT_NUM", nullable = true)
    private String oldAccountNumber;

    @Column(name = "OLD_SPC_DVSN_ID", nullable = true)
    private String oldSpcDivisionId;

    @Column(name = "OLD_ACCOUNT_ID", nullable = true)
    private Long oldAccountId;

    @Column(name = "ACCOUNT_NUM_CHG_DT", nullable = true)
    private LocalDate accountNumberChangeDate;

    @Column(name = "TOKEN", nullable = true)
    private String token;

    @Column(name = "ACCOUNT_NUMBER", nullable = true)
    private String accountNumber;

    @Column(name = "ROUTING_NUMBER", nullable = true)
    private String routingNumber;

    @Column(name = "AVS_RESP", nullable = true)
    private String avsResponseCode;

    @Column(name = "CVV_RESP", nullable = true)
    private String cvvResponseCode;

    @Column(name = "DEVICEID", nullable = true)
    private String originDeviceid;
    @Column(name = "IPADDRESS", nullable = true)
    private String ipaddress;

    @Column(name = "DEVICEFINGERPRINT", nullable = true)
    private String devicefingerprint;

    @Column(name = "PREFERREDUSERNAME", nullable = true)
    private String preferredusername;

    @Column(name = "IDENTITYGUID", nullable = true)
    private String identityguid;

}
