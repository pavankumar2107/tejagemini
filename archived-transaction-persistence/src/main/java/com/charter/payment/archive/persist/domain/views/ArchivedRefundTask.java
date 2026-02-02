package com.charter.payment.archive.persist.domain.views;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name="V_CSUI_APP_REFUND_TXN_SEARCH")
@NamedStoredProcedureQuery(
        name = "SP_GET_REFUND_SEARCH_DATA",
        procedureName = "SPS_REPORTING.PKG_APP_CSUI_REFUND_DATA.SP_GET_REFUND_SEARCH_DATA",
        resultClasses = {ArchivedRefundTask.class},
        parameters = {
                @StoredProcedureParameter(name = "in_tbl_source", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_action", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_user_id", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_statuses", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_spc_dvsn_id", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_reversal_statuses", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_ref_att_statuses", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_resolved", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_handled_externally", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "out_refund_txn_search_cursor", type = Class.class, mode = ParameterMode.REF_CURSOR)
        }
)
@Data
@IdClass(ArchivedRefundTaskId.class)
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ArchivedRefundTask {
    @Id
    @Column(name="ORIGINAL_DEPOSIT_TRANS_ID", nullable = true)
    private String originalDepositTransId;

    @Column(name="REFUND_TRANSID", nullable = true)
    private String refundTransId;

    @Id
    @Column(name="SPECTRUM_CORE_DIVISION_ID", nullable = true)
    private String spectrumCoreDivisionId;

    @Id
    @Column(name="BILLING_ACCOUNT_NUMBER", nullable = true)
    private String billingAccountNumber;

    @Column(name="SPS_TBL_SOURCE", nullable = true)
    private String spsTblSource;

    @Column(name="CREATED_AT", nullable = true)
    private Instant createdAt;

    @Column(name="DEPOSIT_AMOUNT", nullable = true)
    private BigDecimal depositAmount;

    @Column(name="AMOUNT", nullable = true)
    private BigDecimal amount;

    @Column(name="STATUS", nullable = true)
    private String status;

    @Column(name="USER_ID", nullable = true)
    private String userId;

    @Column(name="ASSIGNED_TO", nullable = true)
    private String assignedTo;

    @Column(name="APPROVED_BY", nullable = true)
    private String approvedBy;

    @Column(name="REVERSAL_AMOUNT", nullable = true)
    private BigDecimal reversalAmount;

    @Column(name="REVERSAL_STATUS", nullable = true)
    private String reversalStatus;

    @Column(name="APPROVAL_TIMESTAMP", nullable = true)
    private String approvalTimestamp;

    @Column(name="APPROVED_BY_ID", nullable = true)
    private String approvedById;

    @Column(name="RESOLVED", nullable = true)
    private Boolean resolved;

    @Column(name="EXCN_ID", nullable = true)
    private String exceptionId;

    @Column(name="DEPOSIT_DATE", nullable = true)
    private LocalDate depositDate;

    @Column(name="REFUND_REASON", nullable = true)
    private String refundReason;

    @Column(name="NOTES", nullable = true)
    private String notes;

    @Column(name="REVERSAL_TYPE", nullable = true)
    private String reversalType;

    @Column(name="REVERSAL_ID", nullable = true)
    private String reversalId;

    @Column(name="REVERSAL_NOTES", nullable = true)
    private String reversalNotes;

    @Column(name="BILLER_INSTANCE", nullable = true)
    private String billerInstance;

    @Column(name="REF_ATT_STATUS", nullable = true)
    private String refAttStatus;

    @Column(name="PURGE_FLAG", nullable = true)
    private Boolean purgeFlag;

    @Column(name="HANDLED_EXTERNALLY", nullable = true)
    private Boolean handledExternally;

    @Column(name="PROVIDER_REF_TXN_ID", nullable = true)
    private String providerRefTxnId;

    @Column(name="ORIG_DEPOSIT_DATE", nullable = true)
    private Instant origDepositDate;

    @Column(name="FAILURE_REASON_MESSAGE", nullable = true)
    private String failureReasonMessage;
}
