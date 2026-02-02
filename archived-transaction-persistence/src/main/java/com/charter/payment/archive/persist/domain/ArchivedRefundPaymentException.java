package com.charter.payment.archive.persist.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@IdClass(ArchivedRefundId.class)
@Table(name = "T_REFUND_TRANSACTIONS")
@Data
@NoArgsConstructor
public class ArchivedRefundPaymentException {

    @Id
    @Column(name = "TRANS_ID", nullable = false)
    private String transactionId;

    @Id
    @Column(name = "ACCOUNT_NUM", nullable = true)
    private String accountNumber;

    @Id
    @Column(name = "ORIG_TRANS_ID", nullable = true)
    private String originalDepositTransactionId;

    @Column(name = "ORIG_PROVIDER_REF_TXN_ID", nullable = true)
    private String originalProviderRefTransactionId;

    @Column(name = "REFUND_REQUEST_EXCEPTION_ID", nullable = true)
    private String refundRequestId;

    @Column(name = "SOURCE", nullable = true)
    private String source;

    @Column(name = "CHANNEL", nullable = true)
    private String channel;

    @Column(name = "CHANNEL_TXN_ID", nullable = true)
    private String channelTransactionId;

    @Column(name = "AGENT_ID", nullable = true)
    private String agentId;

    @Column(name = "ORDER_NUM", nullable = true)
    private String orderNumber;

    @Column(name = "COMPANY", nullable = true)
    private String company;

    @Column(name = "SPC_DVSN_ID", nullable = true)
    private String spcDivisionId;

    @Column(name = "ACCOUNT_ID", nullable = true)
    private Long accountId;

    @Column(name = "SPM_ID", nullable = true)
    private Integer spmId;

    @Column(name = "PYMT_METHOD", nullable = true)
    private String paymentMethod;

    @Column(name = "PYMT_TYPE", nullable = true)
    private String paymentType;

    @Column(name = "PYMT_METHOD_TYPE", nullable = true)
    private String paymentMethodType;

    @Column(name = "LAST_FOUR", nullable = true)
    private String lastFour;

    @Column(name = "AMOUNT", nullable = true)
    private BigDecimal amount;

    @Column(name = "ORIG_AMOUNT", nullable = true)
    private BigDecimal originalAmount;

    @Column(name = "REASON", nullable = true)
    private String reasonCode;

    @Column(name = "STATUS", nullable = true)
    private String status;

    @Column(name = "RECEIPT_TIMESTAMP", nullable = true)
    private Instant receiptTimestamp;

    @Column(name = "PROCESSED_TIMESTAMP", nullable = true)
    private Instant processedTimestamp;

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

    @Column(name = "NOTES", nullable = true)
    private String notes;
}
