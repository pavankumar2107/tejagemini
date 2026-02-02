package com.charter.payment.archive.persist.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "T_RETURNED_TRANSACTIONS")
@Data
@NoArgsConstructor
public class ArchivedReturnPaymentException {

    @Id
    @Column(name = "TRANS_ID", nullable = false)
    private String transactionId;

    @Column(name = "ORIGINAL_DEPOSIT_ID", nullable = true)
    private Long originalDepositId;

    @Column(name = "COMPANY", nullable = true)
    private String company;

    @Column(name = "ACCOUNT_NUM", nullable = true)
    private String accountNumber;

    @Column(name = "SPC_DVSN_ID", nullable = true)
    private String spcDivisionId;

    @Column(name = "LAST_FOUR", nullable = true)
    private String lastFour;

    @Column(name = "STATUS", nullable = true)
    private String status;

    @Column(name = "EXCEPTION", nullable = true)
    private Boolean exception;

    @Column(name = "FEE_AMOUNT_COLLECTED", nullable = true)
    private BigDecimal feeAmountCollected; //Check with Sebastian

    @Column(name = "FEE_AMOUNT_DUE", nullable = true)
    private BigDecimal feeAmountDue; //Check with Sebastian

    @Column(name = "FUNDING_LOCATION", nullable = true)
    private String fundingLocation;

    @Column(name = "PROVIDER_REF_ID", nullable = true)
    private String providerReferenceId;

    @Column(name = "RETURN_AMOUNT_COLLECTED", nullable = true)
    private BigDecimal returnAmountCollected;

    @Column(name = "RETURN_AMOUNT_DUE", nullable = true)
    private BigDecimal returnAmountDue;

    @Column(name = "RETURN_FILENAME", nullable = true)
    private String returnFileName;

    @Column(name = "RETURN_REASON", nullable = true)
    private String reasonCode;

    @Column(name = "RETURN_STATUS", nullable = true)
    private String returnStatus;

    @Column(name = "RETURN_TYPE", nullable = true)
    private String returnType;

    @Column(name = "SEQUENCE_NUMBER", nullable = true)
    private String sequenceNumber;

    @Column(name = "TRANSACTION_DIVISION_ID", nullable = true)
    private String transactionDivisionId;

    @Column(name = "PROVIDED_RETURN_REASON", nullable = true)
    private String providedReturnReason;

    @Column(name = "ORIGINAL_TRANSACTION_DATE", nullable = true)
    private LocalDate originalTransactionDate;

    @Column(name = "CREATED_AT", nullable = true)
    private Instant createdAt;

    @Column(name = "UPDATED_AT", nullable = true)
    private Instant updatedAt;

    @Column(name = "PROCESSED_TIMESTAMP", nullable = true)
    private Instant processedTimestamp;

    @Column(name = "ECP_RETURN_DATE", nullable = true)
    private LocalDate ecpReturnDate;

    @Column(name = "FORTE_RETURN_DATE", nullable = true)
    private LocalDate forteReturnDate;

    @Column(name = "NOTES", nullable = true)
    private String notes;

    @Column(name = "ID", nullable = true)
    private Long id;

    @Column(name = "EXCN_ID", nullable = true)
    private String exceptionId;

    @Column(name = "CHANNEL", nullable = true)
    private String channel;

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
}
