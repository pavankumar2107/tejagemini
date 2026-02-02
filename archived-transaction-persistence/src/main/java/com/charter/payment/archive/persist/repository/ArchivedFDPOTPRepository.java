package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedFDPOTPTransaction;
import com.charter.payment.archive.persist.domain.FDPOTPCompositeID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ArchivedFDPOTPRepository extends JpaRepository<ArchivedFDPOTPTransaction, FDPOTPCompositeID>, ArchivedFDPOTPRepositoryCustom {

    @Query(value = "SELECT" +
            "    TRANS_ID," +
            "    PROVIDER_REF_TXN_ID," +
            "    STATUS," +
            "    CHANNEL," +
            "    TERMINAL_ID," +
            "    AGENT_ID," +
            "    CHANNEL_TXN_ID," +
            "    null as SOURCE_TRANS_ID," +
            "    null as SOURCE," +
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
            "    null as POSTING_STATUS," +
            "    EFFECTIVE_DATE," +
            "    null as PRE_PROCESS_ERROR," +
            "    null as RESPONSE_CODE," +
            "    null as PROVIDER_RESPONSE_CODE," +
            "    null as REASON_TEXT," +
            "    RECEIPT_TIMESTAMP," +
            "    ACKNOWLEDGED_TIMESTAMP," +
            "    null as TRANS_DATE," +
            "    PROCESSED_TIMESTAMP," +
            "    ORDER_NUM," +
            "    CHECK_NUM," +
            "    DEVICE_ID," +
            "    LINE_ID," +
            "    AGENT_ASSIST," +
            "    ID," +
            "    PYMT_ALLOCATION_ID," +
            "    LEVEL2_ID," +
            "    LEVEL3_ID," +
            "    PREPAID," +
            "    RELOADABLE_CARD," +
            "    PINLESS_DEBIT," +
            "    ENHANCED_PROCESSING," +
            "    RETURN," +
            "    CHARGEBACK," +
            "    REFUND," +
            "    TRANSACTION_TYPE," +
            "    TRANSACTION_DIVISION," +
            "    R_CREATED_DATE," +
            "    R_MODIFIED_DATE," +
            "    null as CONTENT_FILENAME," +
            "    ACCOUNT_NUM_SPC_DVSN_ID," +
            "    OLD_ACCOUNT_NUM," +
            "    OLD_SPC_DVSN_ID," +
            "    OLD_ACCOUNT_ID," +
            "    ACCOUNT_NUM_CHG_DT," +
            "    'FDP_OTP' as DISCRIMINATOR_VALUE," +
            "    DEVICEID," +
            "    IPADDRESS," +
            "    DEVICEFINGERPRINT," +
            "    PREFERREDUSERNAME," +
            "    IDENTITYGUID" +
            "    FROM T_FDP_OTP_TRANSACTIONS" +
            "    WHERE TRANS_ID = :transactionId",nativeQuery = true)
    ArchivedFDPOTPTransaction findFDPOTPByTransactionId(String transactionId);
}
