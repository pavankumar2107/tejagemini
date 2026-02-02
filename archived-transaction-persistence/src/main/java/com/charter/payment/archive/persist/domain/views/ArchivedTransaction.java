package com.charter.payment.archive.persist.domain.views;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;


@Entity
@Data
@IdClass(ArchivedTransactionId.class)
@NamedStoredProcedureQuery(
        name = "SP_GET_TXN_DATA",
        procedureName = "SPS_REPORTING.PKG_APP_CSUI_TXN_DETAILS.SP_GET_TXN_DATA",
        resultClasses = {ArchivedTransaction.class},
        parameters = {
                @StoredProcedureParameter(name = "in_tbl_source", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_action", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_trans_id", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_acct_num", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_spc_dvsn_id", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_from_ts", type = LocalDateTime.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_to_ts", type = LocalDateTime.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_prov_ref_trans_id", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_pymt_method", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_pymt_type", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_last_four", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_first_six", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_amt_from", type = BigDecimal.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_amt_to", type = BigDecimal.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_token", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_eft_acct_num", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_eft_routing_num", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_status", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_refund_trans_id", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "out_pymt_txn_ref_cursor", type = void.class, mode = ParameterMode.REF_CURSOR)
        }
)
public class ArchivedTransaction {
    @Column(name = "SPS_TBL_SOURCE", length = 25)
    private String spsTableSource;

    @Id
    @Column(name = "TRANS_ID", length = 255)
    private String transId;

    @Column(name = "CHANNEL", length = 1020)
    private String channel;

    @Column(name = "TERMINAL_ID", length = 1020)
    private String terminalId;

    @Column(name = "AGENT_ID", length = 1020)
    private String agentId;

    @Column(name = "CHANNEL_TXN_ID", length = 1020)
    private String channelTxnId;

    @Column(name = "ALLOC_ACCOUNT_NUM", length = 1020)
    private String allocAccountNum;

    @Column(name = "ALLOC_SPC_DVSN_ID", length = 1020)
    private String allocSpcDvsnId;

    @Column(name = "STATEMENT_CODE", length = 1020)
    private String statementCode;

    @Column(name = "ACCOUNT_ID", length = 40)
    private String accountId;

    @Column(name = "PYMT_TYPE", length = 1020)
    private String pymtType;

    @Column(name = "PYMT_METHOD_TYPE", length = 1020)
    private String pymtMethodType;

    @Column(name = "HOLDERNAME", length = 1020)
    private String holderName;

    @Column(name = "AMOUNT", precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "EFFECTIVE_DATE")
    private Date effectiveDate;

    @Column(name = "PROCESSED_TIMESTAMP")
    private Instant processedTimestamp;

    @Column(name = "RECEIPT_TIMESTAMP")
    private Instant receiptTimestamp;

    @Column(name = "STATUS", length = 1020)
    private String status;

    @Column(name = "ACKNOWLEDGED_TIMESTAMP")
    private Instant acknowledgedTimestamp;

    @Column(name = "PYMT_METHOD", length = 1020)
    private String pymtMethod;

    @Column(name = "COMPANY", length = 6)
    private String company;

    @Column(name = "EXPIRY_MONTH", length = 2)
    private String expiryMonth;

    @Column(name = "EXPIRY_YEAR", length = 4)
    private String expiryYear;

    @Column(name = "FIRST_SIX", length = 24)
    private String firstSix;

    @Column(name = "LAST_FOUR", length = 16)
    private String lastFour;

    @Column(name = "SPM_ID", length = 1020)
    private String spmId;

    @Column(name = "PYMT_ALLOCATION_ID")
    private Long pymtAllocationId;

    @Column(name = "ORDER_NUM", length = 1020)
    private String orderNum;

    @Column(name = "CHECK_NUM", length = 1020)
    private String checkNum;

    @Column(name = "DEVICE_ID", length = 255)
    private String deviceId;

    @Column(name = "LINE_ID", length = 255)
    private String lineId;

    @Column(name = "AGENT_ASSIST")
    private Long agentAssist;

    @Column(name = "PROVIDER_REF_TXN_ID", length = 1020)
    private String providerRefTxnId;

    @Column(name = "LEVEL2_ID")
    private Integer level2Id;

    @Column(name = "LEVEL3_ID")
    private Integer level3Id;

    @Column(name = "TRANSACTION_TYPE", length = 1020)
    private String transactionType;

    @Column(name = "TRANSACTION_DIVISION", length = 1020)
    private String transactionDivision;

    @Column(name = "PROVIDER_MESSAGE", length = 1020)
    private String providerMessage;

    @Column(name = "PROVIDER_RESPONSE_CODE", length = 1020)
    private String providerResponseCode;

    @Column(name = "PYMT_ADVICE_CODE", length = 10)
    private String pymtAdviceCode;

    @Column(name = "PYMT_BRAND_RESPONSE_CODE", length = 10)
    private String pymtBrandResponseCode;

    @Column(name = "PYMT_BRAND_RESPONSE_CODE_CATG", length = 10)
    private String pymtBrandResponseCodeCatg;

    @Column(name = "PYMT_SUB_TYPE", length = 1020)
    private String pymtSubType;

    @Column(name = "PYMT_SUB_TYPE_DESC", length = 255)
    private String pymtSubTypeDesc;

    @Column(name = "STATEMENT_CODE_DESC", length = 255)
    private String statementCodeDesc;

    // EFT specific fields
    @Column(name = "ACCOUNT_NUMBER", length = 1020)
    private String accountNumber;

    @Column(name = "EFT_ACTION_CODE", length = 1020)
    private String eftActionCode;

    @Column(name = "ROUTING_NUMBER", length = 1020)
    private String routingNumber;

    @Column(name = "VIRTUAL", length = 1)
    private String virtual;

    @Column(name = "ACTUAL_LAST_FOUR", length = 4)
    private String actualLastFour;

    @Column(name = "THIRD_PARTY_VERIFIED", length = 255)
    private String thirdPartyVerified;

    // Card specific fields
    @Column(name = "PREPAID")
    private Boolean prepaid;

    @Column(name = "RELOADABLE_CARD")
    private Boolean reloadableCard;

    @Column(name = "PINLESS_DEBIT")
    private Integer pinlessDebit;

    @Column(name = "ENHANCED_PROCESSING", length = 1020)
    private String enhancedProcessing;

    @Column(name = "TOKEN", length = 1020)
    private String token;

    @Column(name = "ZIPCODE", length = 255)
    private String zipcode;

    @Column(name = "COUNTRY_CODE", length = 3)
    private String countryCode;

    @Column(name = "DURBIN_REGULATED")
    private Integer durbinRegulated;

    @Column(name = "SIGNATURE_DEBIT")
    private Integer signatureDebit;

    @Column(name = "COMMERCIAL_CARD")
    private Integer commercialCard;

    @Column(name = "HEALTHCARE_CARD")
    private Integer healthcareCard;

    @Column(name = "L3_ELIGIBLE")
    private Integer l3Eligible;

    @Column(name = "AFFLUENT_CATEGORY")
    private Integer affluentCategory;

    @Column(name = "PAYROLL_CARD")
    private Integer payrollCard;

    @Column(name = "AVS_RESP", length = 1020)
    private String avsResp;

    @Column(name = "CVV_RESP", length = 1020)
    private String cvvResp;

    @Column(name = "CVV_CD", length = 255)
    private String cvvCd;

    @Column(name = "AVS_CD", length = 255)
    private String avsCd;

    // Personal Information fields
    @Column(name = "FIRSTNAME", length = 255)
    private String firstName;

    @Column(name = "LASTNAME", length = 255)
    private String lastName;

    @Column(name = "PHONENUMBER", length = 255)
    private String phoneNumber;

    @Column(name = "PROSPECT_ID", length = 255)
    private String prospectId;

    @Column(name = "PROSPECT_TYPE", length = 255)
    private String prospectType;

    @Column(name = "SESSIONID", length = 255)
    private String sessionId;

    @Column(name = "ALLOC_ACCOUNT_ID", length = 255)
    private String allocAccountId;

    @Column(name = "ALLOC_ACCOUNT_TYPE", length = 255)
    private String allocAccountType;

    @Column(name = "ALLOC_ACCOUNT_NAME", length = 255)
    private String allocAccountName;

    @Column(name = "BILLERPAYMENTSTATUS", length = 255)
    private String billerPaymentStatus;

    @Column(name = "AUTH_CODE", length = 255)
    private String authCode;

    @Column(name = "ENTRY_TIMESTAMP")
    private Instant entryTimestamp;

    // Item related fields
    @Column(name = "ITEM_NUMBER", length = 255)
    private String itemNumber;

    @Column(name = "ITEM_TYPE", length = 255)
    private String itemType;

    @Column(name = "ITEM_AMOUNT", length = 255)
    private String itemAmount;

    @Column(name = "ITEM_DUE_DATE")
    @Temporal(TemporalType.DATE)
    private Date itemDueDate;

    @Column(name = "SUB_ACC_TYPE", length = 255)
    private String subAccType;

    @Column(name = "SUB_ACC_NAME", length = 255)
    private String subAccName;

    @Column(name = "SUB_ACC_ID", length = 255)
    private String subAccId;

    // Metadata fields
    @Column(name = "IPADDRESS", length = 255)
    private String ipAddress;

    @Column(name = "DEVICEID", length = 255)
    private String deviceId2;

    @Column(name = "DEVICEFINGERPRINT", length = 255)
    private String deviceFingerprint;

    @Column(name = "PREFERREDUSERNAME", length = 255)
    private String preferredUsername;

    @Column(name = "IDENTITYGUID", length = 255)
    private String identityGuid;

    // Source related fields
    @Column(name = "SOURCE_TRANS_ID", length = 255)
    private String sourceTransId;

    @Column(name = "SOURCE", length = 255)
    private String source;

    @Column(name = "PRE_PROCESS_ERROR", length = 255)
    private String preProcessError;
    @Column(name = "RESPONSE_CODE", length = 255)
    private String responseCode;

    @Column(name = "REASON_TEXT", length = 255)
    private String reasonText;

    @Column(name = "TRANS_DATE", length = 255)
    private String transDate;

    @Column(name = "CONTENT_FILENAME", length = 255)
    private String contentFilename;

    @Column(name = "ORIGINAL_SOURCE_TRANS_ID", length = 255)
    private String originalSourceTransId;

    @Column(name = "RETRY_COUNT", length = 255)
    private String retryCount;

    @Column(name = "ORIGINAL_SPS_TRANS_ID", length = 255)
    private String originalSpsTransId;

    @Column(name = "MOP_RESP_CD", length = 255)
    private String mopRespCd;

    @Column(name = "SPC_DVSN", length = 255)
    private String spcDvsn;

    @Column(name = "SPC_ID", length = 255)
    private String spcId;

    @Column(name = "PURGE_FLAG", length = 1)
    private String purgeFlag;

    @Column(name = "RETURN", length = 1)
    private String hasReturns;

    @Column(name = "CHARGEBACK", length = 1)
    private String hasChargeback;

    @Column(name = "REFUND", length = 1)
    private String hasRefund;

    @Column(name = "MISAPPLIED", length = 1)
    private String hasMisapplied;

    @Column(name = "REFUNDABLE_FLAG", length = 10)
    private String refundableFlag;

    @Column(name = "PRIORRETURN_FLAG", length = 10)
    private String priorreturnFlag;

    @Column(name = "CHARGEBACKINPROGRESS", length = 10)
    private String chargebackInProgress;

    @Column(name = "HASACTIVEREFUNDEXCEPTION", length = 10)
    private String hasActiveRefundException;

    @Column(name = "HASREFUNDEXCEPTION", length = 10)
    private String hasRefundException;

    @Column(name = "LAST_UPDATED_DATE")
    @Temporal(TemporalType.DATE)
    private Date lastUpdatedDate;

    @Column(name = "NON_MISAPPLIED_CNT")
    private Integer nonMisappliedCnt;

    @Column(name = "INCOM_MISAPPLIED_CNT")
    private Integer incomMisappliedCnt;
    @Column(name = "BILLER_INSTANCE_ID")
    private String billerInstance;
}

