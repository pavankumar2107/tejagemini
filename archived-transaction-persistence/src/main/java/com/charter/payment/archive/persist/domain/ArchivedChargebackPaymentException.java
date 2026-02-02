package com.charter.payment.archive.persist.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@IdClass(ArchivedChargebackId.class)
@Table(name = "T_CHARGEBACK_TRANSACTIONS")
@Data
@NoArgsConstructor
public class ArchivedChargebackPaymentException {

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
    private String chargebackStatus;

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

    @Column(name = "PE_CREATED_AT", nullable = true)
    private Instant peCreatedDate;
}
