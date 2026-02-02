package com.charter.payment.archive.persist.domain.views;

import com.charter.payment.archive.persist.domain.ArchivedMisappliedPaymentId;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Where;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@IdClass(ArchivedMisappliedPaymentId.class)
@NamedStoredProcedureQuery(
        name = "SP_GET_MISAPPLIED_TXN_DATA",
        procedureName = "SPS_REPORTING.PKG_APP_CSUI_MISAPPLIED_DATA.SP_GET_MISAPPLIED_TXN_DATA",
        resultClasses = ArchivedMisappliedPayment.class,
        parameters = {
                @StoredProcedureParameter(name = "in_tbl_source", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_trans_id", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "out_misapplied_txn_cursor", type = void.class, mode = ParameterMode.REF_CURSOR)
        }
)
@Data
@NoArgsConstructor
public class ArchivedMisappliedPayment {
    @Id
    @Column(name = "TRANS_ID", nullable = false)
    private String transactionId;

    @Id
    @Column(name = "PYMT_ALLOCATION_ID", nullable = true)
    private Long paymentAllocationId;

    @Id
    @Column(name = "EXCN_ID", nullable = true)
    private String exceptionId;

    @Column(name = "ACCOUNT_NUM", nullable = true)
    private String accountNumber;

    @Column(name = "ACCOUNT_NUM_CHG_DT", nullable = true)
    private LocalDate accountNumberChangeDate;

    @Column(name = "ACCOUNT_NUM_SPC_DVSN_ID", nullable = true)
    private String accountNumberSpcDivisionId;

    @Column(name = "ADJ_ACKNOWLEDGED_DT", nullable = true)
    private Instant adjustmentAcknowledgedTimestamp;

    @Column(name = "ADJ_ATTEMPT_CNT", nullable = true)
    private Integer adjustmentAttemptCount;

    @Column(name = "ADJ_CODE", nullable = true)
    private String adjustmentCode;

    @Column(name = "ADJ_DESCRIPTION", nullable = true)
    private String adjustmentDescription;

    @Column(name = "ADJ_ERR_DESC", nullable = true)
    private String adjustmentErrorDescription;

    @Column(name = "ADJ_ERR_MESSAGE", nullable = true)
    private String adjustmentErrorMessage;

    @Column(name = "ADJ_ERR_SOURCE", nullable = true)
    private String adjustmentErrorSource;

    @Column(name = "ADJ_HTTP_CODE", nullable = true)
    private String adjustmentHttpCode;

    @Column(name = "ADJ_REASON_CODE", nullable = true)
    private String adjustmentReasonCode;

    @Column(name = "ADJ_STATUS", nullable = true)
    private String adjustmentStatus;

    @Column(name = "AMOUNT", nullable = true)
    private BigDecimal amount;

    @Column(name = "AMOUNT_TYPE", nullable = true)
    private String amountType;

    @Column(name = "APPROVED_AT", nullable = true)
    private Instant approvedAt;

    @Column(name = "APPROVER", nullable = true)
    private String approver;

    @Column(name = "ASSIGNED_TO", nullable = true)
    private String assignedTo;

    @Column(name = "ASSIGNED_USERID", nullable = true)
    private String assignedUserId;

    @Column(name = "BILLER_NOTIF_ID", nullable = true)
    private Long billerNotificationId;

    @Column(name = "COMPLETION_STATUS", nullable = true)
    private String completionStatus;

    @Column(name = "CREATED_AT", nullable = true)
    private Instant createdAt;

    @Column(name = "CREATED_BY", nullable = true)
    private String createdBy;

    @Column(name = "HOLDERNAME", nullable = true)
    private String holderName;

    @Column(name = "NOTES", nullable = true)
    private String notes;

    @Column(name = "OLD_ACCOUNT_ID", nullable = true)
    private Long oldAccountId;

    @Column(name = "OLD_ACCOUNT_NUM", nullable = true)
    private String oldAccountNumber;

    @Column(name = "OLD_SPC_DVSN_ID", nullable = true)
    private String oldSpcDivisionId;

    @Column(name = "PYMT_METHOD", nullable = true)
    private String paymentMethod;

    @Column(name = "PYMT_METHOD_TYPE", nullable = true)
    private String paymentMethodType;

    @Column(name = "PYMT_TYPE", nullable = true)
    private String paymentType;

    @Column(name = "R_CREATED_DATE", nullable = true)
    private LocalDate createdDate;

    @Column(name = "R_MODIFIED_DATE", nullable = true)
    private LocalDate modifiedDate;

    @Column(name = "SPC_DVSN_ID", nullable = true)
    private String spcDivisionId;

    @Column(name = "STATUS", nullable = true)
    private String status;

    @Column(name = "TICKET_NUMBER", nullable = true)
    private String ticketNumber;

    @Column(name = "BILLER_NOTIFY_STATUS", nullable = true)
    private String billerNotifyStatus;

    @Column(name = "BILLER_NOTIFICATION_TIMESTAMP", nullable = true)
    private Instant billerNotifyTimestamp;

    @Column(name = "SPS_TBL_SOURCE", nullable = true)
    private String spsTblSource;
}
