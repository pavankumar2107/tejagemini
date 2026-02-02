package com.charter.payment.archive.persist.domain.views;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;

@Entity
@IdClass(ArchivedReturnedTransactionId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@NamedStoredProcedureQuery(name = "SP_GET_RETURN_TXN_DATA",
procedureName = "SPS_REPORTING.PKG_APP_CSUI_RETURN_DATA.SP_GET_RETURN_TXN_DATA",
resultClasses = {ArchivedReturnedTransaction.class},
parameters = {
        @StoredProcedureParameter(name = "in_tbl_source", type = String.class, mode = ParameterMode.IN),
        @StoredProcedureParameter(name = "in_trans_id", type = String.class, mode = ParameterMode.IN),
        @StoredProcedureParameter(name = "out_return_txn_cursor", type = void.class, mode = ParameterMode.REF_CURSOR)
})
public class ArchivedReturnedTransaction {
    @Id
    @Column(name = "EXCN_ID", nullable = true)
    private String excnId;
    @Id
    @Column(name = "ORIGINAL_DEPOSIT_ID", nullable = true)
    private Long originalDepositId;
    @Id
    @Column(name = "RETURN_STATUS", nullable = true)
    private String returnStatus;
    @Column(name = "ACCOUNT_NUM", nullable = true)
    private String accountNum;
    @Column(name = "ACCOUNT_NUM_CHG_DT", nullable = true)
    private Date accountNumCHGDt;
    @Column(name = "ACCOUNT_NUM_SPC_DVSN_ID", nullable = true)
    private String accountNumSpcDvsnId;
    @Column(name = "ALLOC_AMOUNT", nullable = true)
    private BigDecimal allocAmount;
    @Column(name = "CHANNEL", nullable = true)
    private String channel;
    @Column(name = "COMPANY", nullable = true)
    private String company;
    @Column(name = "CREATED_AT", nullable = true)
    private Instant createdAt;
    @Column(name = "ECP_RETURN_DATE", nullable = true)
    private Date ecpReturnedDate;
    @Column(name = "FEE_AMOUNT_COLLECTED", nullable = true)
    private BigDecimal feeAmountCollected;
    @Column(name = "FEE_AMOUNT_DUE", nullable = true)
    private BigDecimal feeAmountDue;
    @Column(name = "FORTE_RETURN_DATE", nullable = true)
    private Date forteReturnedDate;
    @Column(name = "FUNDING_LOCATION", nullable = true)
    private String fundingLocation;
    @Column(name = "ID", nullable = true)
    private Long id;
    @Column(name = "LAST_FOUR", nullable = true)
    private String lastFour;
    @Column(name = "NOTES", nullable = true)
    private String notes;
    @Column(name = "OLD_ACCOUNT_ID", nullable = true)
    private Long oldAccountId;
    @Column(name = "OLD_ACCOUNT_NUM", nullable = true)
    private String oldAccountNum;
    @Column(name = "OLD_SPC_DVSN_ID", nullable = true)
    private String oldSpcDvsnId;
    @Column(name = "ORIGINAL_TRANSACTION_DATE", nullable = true)
    private Date originalTransactionDate;
    @Column(name = "PA_ID", nullable = true)
    private Long paId;
    @Column(name = "PROCESSED_TIMESTAMP", nullable = true)
    private Instant processedTimestamp;
    @Column(name = "PROVIDED_RETURN_REASON", nullable = true)
    private String providedReturnReason;
    @Column(name = "PROVIDER_REF_ID", nullable = true)
    private String providerRefId;
    @Column(name = "RETURN_AMOUNT_COLLECTED", nullable = true)
    private BigDecimal returnAmountCollected;
    @Column(name = "RETURN_AMOUNT_DUE", nullable = true)
    private BigDecimal returnAmountDue;
    @Column(name = "RETURN_FEE_SERVICE_CD", nullable = true)
    private String returnFeeServiceCd;
    @Column(name = "RETURN_FILENAME", nullable = true)
    private String return_fileName;
    @Column(name = "RETURN_REASON", nullable = true)
    private String reasonCode;
    @Column(name = "RETURN_TYPE", nullable = true)
    private String returnType;
    @Column(name = "R_CREATED_DATE", nullable = true)
    private Date returnCreatedDate;
    @Column(name = "R_MODIFIED_DATE", nullable = true)
    private Date returnModifiedDate;
    @Column(name = "SEQUENCE_NUMBER", nullable = true)
    private String sequenceNumber;
    @Column(name = "SPC_DVSN_ID", nullable = true)
    private String spcDvsnId;
    @Column(name = "STATUS", nullable = true)
    private String status;
    @Column(name = "TRANSACTION_DIVISION_ID", nullable = true)
    private String transactionDivisionId;
    @Column(name = "TRANS_ID", nullable = true)
    private String transId;
    @Column(name = "UPDATED_AT", nullable = true)
    private Instant updatedAt;
}