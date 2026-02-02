package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedRecurringTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ArchivedRecurringRepository extends JpaRepository<ArchivedRecurringTransaction, String>,ArchivedRecurringRepositoryCustom {
    @Query(value = "SELECT" +
            "    TRANS_ID," +
            "    null as PROVIDER_REF_TXN_ID," +
            "    null as STATUS," +
            "    null as CHANNEL," +
            "    null as TERMINAL_ID," +
            "    null as AGENT_ID," +
            "    null as CHANNEL_TXN_ID," +
            "    SOURCE_TRANS_ID," +
            "    SOURCE," +
            "    COMPANY," +
            "    ACCOUNT_NUM," +
            "    SPC_DVSN_ID," +
            "    SPC_DVSN," +
            "    SPC_ID," +
            "    STATEMENT_CODE," +
            "    ACCOUNT_ID," +
            "    SPM_ID," +
            "    PYMT_METHOD," +
            "    PYMT_TYPE," +
            "    PYMT_METHOD_TYPE," +
            "    FIRST_SIX," +
            "    LAST_FOUR," +
            "    EXPIRY_MONTH," +
            "    EXPIRY_YEAR," +
            "    HOLDERNAME," +
            "    AMOUNT," +
            "    POSTING_STATUS," +
            "    null as EFFECTIVE_DATE," +
            "    PRE_PROCESS_ERROR," +
            "    RESPONSE_CODE," +
            "    PROVIDER_RESPONSE_CODE," +
            "    REASON_TEXT," +
            "    RECEIPT_TIMESTAMP," +
            "    null as ACKNOWLEDGED_TIMESTAMP," +
            "    TRANS_DATE," +
            "    PROCESSED_TIMESTAMP," +
            "    null as ORDER_NUM," +
            "    null as CHECK_NUM," +
            "    null as DEVICE_ID," +
            "    null as LINE_ID," +
            "    null as AGENT_ASSIST," +
            "    null as ID," +
            "    null as PYMT_ALLOCATION_ID," +
            "    LEVEL2_ID," +
            "    LEVEL3_ID," +
            "    PREPAID," +
            "    RELOADABLE_CARD," +
            "    PINLESS_DEBIT," +
            "    ENHANCED_PROCESSING," +
            "    RETURN," +
            "    CHARGEBACK," +
            "    REFUND," +
            "    null as TRANSACTION_TYPE," +
            "    null as TRANSACTION_DIVISION," +
            "    R_CREATED_DATE," +
            "    R_MODIFIED_DATE," +
            "    CONTENT_FILENAME," +
            "    ACCOUNT_NUM_SPC_DVSN_ID," +
            "    OLD_ACCOUNT_NUM," +
            "    OLD_SPC_DVSN_ID," +
            "    OLD_ACCOUNT_ID," +
            "    ACCOUNT_NUM_CHG_DT," +
            "    'RECURRING' as DISCRIMINATOR_VALUE" +
            "    FROM T_RECURRING_TRANSACTIONS" +
            "    WHERE TRANS_ID = :transactionId", nativeQuery = true)
    ArchivedRecurringTransaction findRecurringTransactionsbyTransactionid(String transactionId);
}