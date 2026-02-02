package com.charter.payment.archive.persist.domain.views;


import com.charter.payment.archive.persist.domain.ArchivedChargebackId;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@IdClass(ArchivedChargebackId.class)
@Data
@NoArgsConstructor
@NamedStoredProcedureQuery(name = "SP_GET_CHARGEBACK_TXN_DATA",
procedureName = "SPS_REPORTING.PKG_APP_CSUI_CHARGEBACK_DATA.SP_GET_CHARGEBACK_TXN_DATA",
resultClasses = {ArchivedChargeback.class},
parameters = {
        @StoredProcedureParameter(name = "in_tbl_source", type = String.class, mode = ParameterMode.IN),
        @StoredProcedureParameter(name = "in_trans_id", type = String.class, mode = ParameterMode.IN),
        @StoredProcedureParameter(name = "out_chargeback_txn_cursor",  type = void.class, mode = ParameterMode.REF_CURSOR),
})
public class ArchivedChargeback {
    @Id
    @Column(name = "TRANS_ID", nullable = false)
    private String transactionId;

    @Column(name="BN_ID", nullable = true)
    private String billerNotificationId;

    @Id
    @Column(name = "CPS_TRANSACTION_ID", nullable = true)
    private String cpsTransactionId;

    @Column(name = "INITIAL_SEQUENCE_NUMBER", nullable = false)
    private String initialSequenceNumber;

    @Column(name = "SEQUENCE_NUMBER", nullable = true)
    private String sequenceNumber;

    @Column(name = "PROVIDER_REF_TXN_ID", nullable = true)
    private String providerReferenceTransactionId;

    @Column(name = "COMPANY", nullable = true)
    private String company;

    @Column(name = "ACCOUNT_NUM", nullable = true)
    private String accountNumber;

    @Column(name = "SPC_DVSN_ID", nullable = true)
    private String spcDivisionId;

    @Column(name = "PYMT_TYPE", nullable = true)
    private String paymentType;

    @Column(name = "PYMT_METHOD_TYPE", nullable = true)
    private String paymentMethodType;

    @Column(name = "FIRST_SIX", nullable = true)
    private String firstSix;

    @Column(name = "LAST_FOUR", nullable = true)
    private String lastFour;

    @Column(name = "TOKEN", nullable = true)
    private String token;

    @Column(name = "CHARGEBACK_STATUS", nullable = true)
    private String chargebackEventType;

    @Column(name = "BILLER_NOTIFICATION_STATUS", nullable = true)
    private String billerNotificationStatus;

    @Column(name = "NOTIFICATION_TYPE", nullable = true)
    private String notificationType;

    @Id
    @Column(name = "EVENT_TYPE", nullable = true)
    private String eventType;

    @Column(name = "AMOUNT", nullable = true)
    private BigDecimal amount;

    @Column(name = "CHARGEBACK_AMOUNT", nullable = true)
    private BigDecimal chargebackAmount;

    @Column(name = "CHARGEBACK_DATE", nullable = true)
    private LocalDate chargebackDate;

    @Column(name = "RESPONSE_DUE_DATE", nullable = true)
    private LocalDate responseDueDate;

    @Column(name = "ADJ_ACKNOWLEDGED_DT", nullable = true)
    private Instant billerNotificationAcknowledgedDate;

    @Column(name = "ID", nullable = true)
    private Long id;

    @Column(name = "CHARGEBACK_FILENAME", nullable = true)
    private String chargebackFileName;

    @Column(name = "REASON_CODE", nullable = true)
    private String reasonCode;

    @Column(name = "SOURCE", nullable = true)
    private String source;

    @Column(name = "TD_NUMBER", nullable = true)
    private String tdNumber;

    @Column(name = "MERCHANT_CATEGORY_CODE", nullable = true)
    private String merchantCategoryCode;

    @Column(name = "CYCLE", nullable = true)
    private String cycle;

    @Column(name = "PA_ID", nullable = true)
    private String paymentAllocationId;

    @Column(name = "SPM_ID", nullable = true)
    private Integer spmId;

    @Column(name = "ORIGINAL_TRANSACTION_DATE", nullable = true)
    private LocalDate originalTransactionDate;

    @Column(name = "STATUS", nullable = true)
    private String status;

    @Column(name = "EXCN_ID", nullable = true)
    private String paymentExceptionId;

    @Column(name = "PA_ADJUSTMENT_TYPE", nullable = true)
    private String paymentAllocationAdjustmentType;

    @Column(name = "ADJ_CREATED_DT", nullable = true)
    private Instant adjCreatedDt;

    @Column(name = "ADJ_UPDATED_DT", nullable = true)
    private Instant adjUpdatedDt;

    @Column(name = "PE_CREATED_AT", nullable = true)
    private Instant peCreatedAt;

    @Column(name = "CHANNEL", nullable = true)
    private String channel;

    @Column(name = "PURGE_FLAG", nullable = true)
    private String purgeFlag;

    @Column(name = "SPS_TBL_SOURCE", nullable = true)
    private String src;

    @Column(name = "CHARGEBACK_EVENT_TS", nullable = true)
    private Instant chargebackEventTimestamp;

    @Column(name = "PE_UPDATED_AT", nullable = true)
    private Instant paymentExceptionUpdatedAt;
}
