package com.charter.payment.archive.persist.domain.views;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.Instant;
import java.time.OffsetDateTime;

@Entity
@Table(name="V_CSUI_APP_REFUND_TXN")
@NamedStoredProcedureQuery(
        name = "sp_get_refund_txn_data",
        procedureName = "SPS_REPORTING.PKG_APP_CSUI_REFUND_DATA.sp_get_refund_txn_data",
        resultClasses = {ArchivedRefundTransaction.class},
        parameters = {
                @StoredProcedureParameter(name = "in_tbl_source", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_trans_id", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "out_refund_txn_cursor", type = void.class, mode = ParameterMode.REF_CURSOR)
        }
)
@Data
@IdClass(ArchivedRefundTransactionId.class)
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ArchivedRefundTransaction {
    @Column(name="TRANS_ID", nullable = false)
    private String transId;
    @Id
    @Column(name="REFUND_REQUEST_EXCEPTION_ID", nullable = true)
    private String refundRequestId;
    @Column(name="ORIG_TRANS_ID", nullable = true)
    private String originalDepositTransactionId;
    @Column(name="ORIG_PROVIDER_REF_TXN_ID", nullable = true)
    private String originalProviderRefTxnId;
    @Column(name="SPS_TBL_SOURCE", nullable = true)
    private String source;
    @Column(name="CHANNEL", nullable = true)
    private String channel;
    @Column(name="CHANNEL_TXN_ID", nullable = true)
    private String channelTxnId;
    @Column(name="AGENT_ID", nullable = true)
    private String agentId;
    @Column(name="ORDER_NUM", nullable = true)
    private String orderNum;
    @Column(name="COMPANY", nullable = true)
    private String company;
    @Column(name="ACCOUNT_NUM", nullable = true)
    private String accountNum;
    @Column(name="SPC_DVSN_ID", nullable = true)
    private String spcDvsnId;
    @Column(name="ACCOUNT_ID", nullable = true)
    private Long accountId;
    @Column(name="SPM_ID", nullable = true)
    private Long spmId;
    @Column(name="PYMT_METHOD", nullable = true)
    private String pmtMethod;
    @Column(name="PYMT_TYPE", nullable = true)
    private String pymtType;
    @Column(name="PYMT_METHOD_TYPE", nullable = true)
    private String pymtMethodType;
    @Column(name="LAST_FOUR", nullable = true)
    private String lastFour;
    @Column(name="AMOUNT", nullable = true)
    private BigDecimal amount;
    @Column(name="ORIG_AMOUNT", nullable = true)
    private BigDecimal originalAmount;
    @Column(name="REASON", nullable = true)
    private String reasonCode;
    @Column(name="STATUS", nullable = true)
    private String status;
    @Column(name="RECEIPT_TIMESTAMP", nullable = true)
    private Instant createdAt;
    @Column(name="PROCESSED_TIMESTAMP", nullable = true)
    private OffsetDateTime processedTimestamp;
    @Column(name="R_CREATED_DATE", nullable = true)
    private Date refundCreatedDate;
    @Column(name="CREATED_BY_USER", nullable = true)
    private String createdByUser;
    @Column(name="CREATED_BY_USERID", nullable = true)
    private String createdByUserId;
    @Column(name="R_MODIFIED_DATE", nullable = true)
    private Date refundModifiedDate;
    @Column(name="ACCOUNT_NUM_SPC_DVSN_ID", nullable = true)
    private String accountNumSpcDvsnId;
    @Column(name="OLD_ACCOUNT_NUM", nullable = true)
    private String oldAccountNum;
    @Column(name="OLD_SPC_DVSN_ID", nullable = true)
    private String oldSpcDvsnId;
    @Column(name="OLD_ACCOUNT_ID", nullable = true)
    private Long oldAccountId;
    @Column(name="ACCOUNT_NUM_CHG_DT", nullable = true)
    private Date accountNumChgDt;
    @Column(name="NOTES", nullable = true)
    private String notes;
    @Column(name="ASSIGNED_TO", nullable = true)
    private String assignedToUserName;
    @Column(name="ASSIGNED_TO_USERID", nullable = true)
    private String assignedToUserId;
    @Column(name="APPROVED_BY", nullable = true)
    private String approvedByUserName;
    @Column(name="APPROVED_BY_ID", nullable = true)
    private String approvedByUserId;
    @Column(name="REF_ATT_STATUS", nullable = true)
    private String refundAttemptStatus;
    @Column(name="REVERSAL_ID", nullable = true)
    private String reversalId;
    @Column(name="REVERSAL_STATUS", nullable = true)
    private String reversalStatus;
    @Column(name="CREATED_AT", nullable = true)
    private Instant refundAttemptCreatedAt;
    @Column(name="REVERSAL_CREATED_AT", nullable = true)
    private Instant reversalCreatedAt;
    @Column(name="REVERSAL_REASON", nullable = true)
    private String reversalReason;
    @Column(name="REVERSAL_NOTES", nullable = true)
    private String reversalNotes;
    @Column(name="REVERSAL_APPROVED_BY_USER", nullable = true)
    private String reversalApprovedByUser;
    @Column(name="REVERSAL_APPROVED_BY_ID", nullable = true)
    private String reversalApprovedByUserId;
    @Column(name="REVERSAL_CREATED_BY_USER", nullable = true)
    private String reversalCreatedByUser;
    @Column(name="REVERSAL_CREATED_BY_USERID", nullable = true)
    private String reversalCreatedByUserId;
    @Column(name="FAILURE_REASON_MESSAGE", nullable = true)
    private String failureReasonMessage;
    @Column(name="FAILURE_SOURCE", nullable = true)
    private String failureSource;
    /*@Column(name="FAILURE_REASON_CODE", nullable = true)
    private String failureReasonCode;*/
    @Column(name="COMPLETED_TIMESTAMP", nullable = true)
    private OffsetDateTime completedTimestamp;
    @Column(name="HANDLED_EXTERNALLY", nullable = true)
    private Boolean refundExceptionHandled;
    @Column(name="REVERSAL_TYPE", nullable = true)
    private String adjustmentType;
    @Column(name="BILLER_INSTANCE", nullable = true)
    private String billerInstance;


}
