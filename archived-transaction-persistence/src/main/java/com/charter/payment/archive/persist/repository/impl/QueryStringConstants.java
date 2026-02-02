package com.charter.payment.archive.persist.repository.impl;

import java.util.Arrays;
import java.util.List;

public class QueryStringConstants {
    static final String ARCHIVED_FDP_OTP_COUNT_QUERY = "SELECT COUNT(*) as c FROM T_FDP_OTP_TRANSACTIONS T ";
    static final String ARCHIVED_FDP_OTP_QUERY = "SELECT" +
            "    T.TRANS_ID," +
            "    T.PROVIDER_REF_TXN_ID," +
            "    T.STATUS," +
            "    T.CHANNEL," +
            "    T.TERMINAL_ID," +
            "    T.AGENT_ID," +
            "    T.CHANNEL_TXN_ID," +
            "    null as SOURCE_TRANS_ID," +
            "    null as SOURCE," +
            "    T.SPM_ID," +
            "    T.PYMT_METHOD," +
            "    T.PYMT_TYPE," +
            "    T.PYMT_METHOD_TYPE," +
            "    T.FIRST_SIX," +
            "    T.LAST_FOUR," +
            "    T.EXPIRY_MONTH," +
            "    T.EXPIRY_YEAR," +
            "    T.HOLDERNAME," +
            "    null as POSTING_STATUS," +
            "    T.EFFECTIVE_DATE," +
            "    null as PRE_PROCESS_ERROR," +
            "    null as RESPONSE_CODE," +
            "    null as PROVIDER_RESPONSE_CODE," +
            "    null as REASON_TEXT," +
            "    T.RECEIPT_TIMESTAMP," +
            "    null as TRANS_DATE," +
            "    T.PROCESSED_TIMESTAMP," +
            "    T.ORDER_NUM," +
            "    T.CHECK_NUM," +
            "    T.DEVICE_ID," +
            "    T.LINE_ID," +
            "    T.AGENT_ASSIST," +
            "    T.ID," +
            "    T.LEVEL2_ID," +
            "    T.LEVEL3_ID," +
            "    T.PREPAID," +
            "    T.RELOADABLE_CARD," +
            "    T.PINLESS_DEBIT," +
            "    T.ENHANCED_PROCESSING," +
            "    T.RETURN," +
            "    T.CHARGEBACK," +
            "    T.REFUND," +
            "    T.MISAPPLIED," +
            "    T.TRANSACTION_TYPE," +
            "    T.TRANSACTION_DIVISION," +
            "    null as CONTENT_FILENAME," +
            "    T.TOKEN," +
            "    T.ACCOUNT_NUMBER," +
            "    T.ROUTING_NUMBER," +
            "    'FDP_OTP' as DISCRIMINATOR_VALUE," +
            "    T.ACCOUNT_NUM_SPC_DVSN_ID," +
            "    T.OLD_ACCOUNT_NUM," +
            "    T.OLD_SPC_DVSN_ID," +
            "    T.OLD_ACCOUNT_ID," +
            "    T.ACCOUNT_NUM_CHG_DT," +
            "    T.PYMT_ALLOCATION_ID," +
            "    T.ACKNOWLEDGED_TIMESTAMP," +
            "    T.AMOUNT," +
            "    T.ACCOUNT_ID," +
            "    T.ACCOUNT_NUM," +
            "    T.SPC_DVSN_ID," +
            "    T.SPC_DVSN," +
            "    T.SPC_ID," +
            "    T.CVV_RESP," +
            "    T.AVS_RESP," +
            "    null AS COMPANY," +
            "    null AS STATEMENT_CODE," +
            "    null AS R_CREATED_DATE," +
            "    null AS R_MODIFIED_DATE," +
            "    T.DEVICEID," +
            "    T.IPADDRESS," +
            "    T.DEVICEFINGERPRINT," +
            "    T.PREFERREDUSERNAME," +
            "    T.IDENTITYGUID" +
            "    FROM SPS_REPORTING.T_FDP_OTP_TRANSACTIONS T ";

    static final String ARCHVIED_RECURRING_COUNT_QUERY = "SELECT COUNT(*) as c FROM T_RECURRING_TRANSACTIONS T ";
    static final String ARCHVIED_RECURRING_QUERY = "SELECT" +
            "    T.TRANS_ID," +
            "    null as PROVIDER_REF_TXN_ID," +
            "    null as STATUS," +
            "    null as CHANNEL," +
            "    null as TERMINAL_ID," +
            "    null as AGENT_ID," +
            "    null as CHANNEL_TXN_ID," +
            "    T.SOURCE_TRANS_ID," +
            "    T.SOURCE," +
            "    T.SPM_ID," +
            "    T.PYMT_METHOD," +
            "    T.PYMT_TYPE," +
            "    T.PYMT_METHOD_TYPE," +
            "    T.FIRST_SIX," +
            "    T.LAST_FOUR," +
            "    T.EXPIRY_MONTH," +
            "    T.EXPIRY_YEAR," +
            "    T.HOLDERNAME," +
            "    T.POSTING_STATUS," +
            "    null as EFFECTIVE_DATE," +
            "    T.PRE_PROCESS_ERROR," +
            "    T.RESPONSE_CODE," +
            "    T.PROVIDER_RESPONSE_CODE," +
            "    T.REASON_TEXT," +
            "    T.RECEIPT_TIMESTAMP," +
            "    T.TRANS_DATE," +
            "    T.PROCESSED_TIMESTAMP," +
            "    null as ORDER_NUM," +
            "    null as CHECK_NUM," +
            "    null as DEVICE_ID," +
            "    null as LINE_ID," +
            "    null as AGENT_ASSIST," +
            "    null as ID," +
            "    T.LEVEL2_ID," +
            "    T.LEVEL3_ID," +
            "    T.PREPAID," +
            "    T.RELOADABLE_CARD," +
            "    T.PINLESS_DEBIT," +
            "    T.ENHANCED_PROCESSING," +
            "    T.RETURN," +
            "    T.CHARGEBACK," +
            "    T.REFUND," +
            "    T.MISAPPLIED," +
            "    null as TRANSACTION_TYPE," +
            "    null as TRANSACTION_DIVISION," +
            "    T.CONTENT_FILENAME," +
            "    T.TOKEN," +
            "    T.ACCOUNT_NUMBER," +
            "    T.ROUTING_NUMBER," +
            "    'RECURRING' as DISCRIMINATOR_VALUE," +
            "    T.ACCOUNT_NUM_SPC_DVSN_ID," +
            "    T.OLD_ACCOUNT_NUM," +
            "    T.OLD_SPC_DVSN_ID," +
            "    T.OLD_ACCOUNT_ID," +
            "    T.ACCOUNT_NUM_CHG_DT," +
            "    null as PYMT_ALLOCATION_ID," +
            "    null as ACKNOWLEDGED_TIMESTAMP," +
            "    T.AMOUNT," +
            "    T.ACCOUNT_ID," +
            "    T.ACCOUNT_NUM," +
            "    T.SPC_DVSN_ID," +
            "    T.SPC_DVSN," +
            "    T.SPC_ID," +
            "    T.CVV_RESP," +
            "    T.AVS_RESP," +
            "    T.COMPANY," +
            "    T.STATEMENT_CODE," +
            "    T.R_CREATED_DATE," +
            "    T.R_MODIFIED_DATE," +
            "    null as DEVICEID," +
            "    null as IPADDRESS," +
            "    null as DEVICEFINGERPRINT," +
            "    null as PREFERREDUSERNAME," +
            "    null as IDENTITYGUID" +
            "    FROM SPS_REPORTING.T_RECURRING_TRANSACTIONS T ";

    static final String UNION_ALL = " UNION ALL ";

    public static List<String> ARCHIVED_FDP_OTP_QUERIES = Arrays.asList(ARCHIVED_FDP_OTP_QUERY, ARCHIVED_FDP_OTP_COUNT_QUERY);

    public static List<String> ARCHIVED_RECURRING_QUERIES = Arrays.asList(ARCHVIED_RECURRING_QUERY, ARCHVIED_RECURRING_COUNT_QUERY);

    public static String ARCHIVED_MISAPPLIED_TASK = "SELECT" +
            "    DISTINCT" +
            "    T.ORIGINAL_DEPOSIT_TRANS_ID," +
            "    T.CREATED_AT," +
            "    T.TICKET_NUMBER," +
            "    T.AMOUNT," +
            "    T.COMBINED_NAME," +
            "    T.STATUS," +
            "    T.USER_ID," +
            "    T.PURGE_FLAG," +
            "    T.SRC," +
            "    T.EXCN_ID," +
            "    T.TOTAL_AMT" +
            "    FROM SPS_REPORTING.V_CSUI_APP_MISAPPLIED_MYTASK T";

    public static String ARCHIVED_REFUND_TRANSACTIONS = "SELECT * " +
            /*"    T.TRANS_ID," +
            "    T.REFUND_REQUEST_EXCEPTION_ID," +
            "    T.ORIG_TRANS_ID," +
            "    T.ORIG_PROVIDER_REF_TXN_ID," +
            "    T.SOURCE," +
            "    T.CHANNEL," +
            "    T.CHANNEL_TXN_ID," +
            "    T.AGENT_ID," +
            "    T.ORDER_NUM," +
            "    T.COMPANY," +
            "    T.ACCOUNT_NUM," +
            "    T.SPC_DVSN_ID," +
            "    T.ACCOUNT_ID," +
            "    T.SPM_ID," +
            "    T.PYMT_METHOD," +
            "    T.PYMT_TYPE," +
            "    T.PYMT_METHOD_TYPE," +
            "    T.LAST_FOUR," +
            "    T.AMOUNT," +
            "    T.ORIG_AMOUNT," +
            "    T.REASON," +
            "    T.STATUS," +
            "    T.RECEIPT_TIMESTAMP," +
            "    T.PROCESSED_TIMESTAMP," +
            "    T.R_CREATED_DATE," +
            "    T.R_MODIFIED_DATE," +
            "    T.ACCOUNT_NUM_SPC_DVSN_ID," +
            "    T.OLD_ACCOUNT_NUM," +
            "    T.OLD_SPC_DVSN_ID," +
            "    T.OLD_ACCOUNT_ID," +
            "    T.ACCOUNT_NUM_CHG_DT," +
            "    T.NOTES" +*/
            "    FROM SPS_REPORTING.V_CSUI_APP_REFUND_TXN T";

    public static String ARCHIVED_MISAPPLIED_PAYMENTS = "SELECT" +
            "    DISTINCT" +
            "    T.TRANS_ID," +
            "    T.PYMT_ALLOCATION_ID," +
            "    T.BILLER_NOTIF_ID," +
            "    T.EXCN_ID," +
            "    T.TICKET_NUMBER," +
            "    T.ACCOUNT_NUM," +
            "    T.SPC_DVSN_ID," +
            "    T.HOLDERNAME," +
            "    T.PYMT_TYPE," +
            "    T.PYMT_METHOD," +
            "    T.PYMT_METHOD_TYPE," +
            "    T.AMOUNT," +
            "    T.AMOUNT_TYPE," +
            "    T.ADJ_CODE," +
            "    T.ADJ_REASON_CODE," +
            "    T.ADJ_DESCRIPTION," +
            "    T.ADJ_STATUS," +
            "    T.STATUS," +
            "    T.COMPLETION_STATUS," +
            "    T.CREATED_AT," +
            "    T.APPROVED_AT," +
            "    T.ADJ_ACKNOWLEDGED_DT," +
            "    T.CREATED_BY," +
            "    T.APPROVER," +
            "    T.NOTES," +
            "    T.ADJ_ATTEMPT_CNT," +
            "    T.ADJ_HTTP_CODE," +
            "    T.ADJ_ERR_DESC," +
            "    T.ADJ_ERR_SOURCE," +
            "    T.ADJ_ERR_MESSAGE," +
            "    T.R_CREATED_DATE," +
            "    T.R_MODIFIED_DATE," +
            "    T.ACCOUNT_NUM_SPC_DVSN_ID," +
            "    T.OLD_ACCOUNT_NUM," +
            "    T.OLD_SPC_DVSN_ID," +
            "    T.OLD_ACCOUNT_ID," +
            "    T.ACCOUNT_NUM_CHG_DT," +
            "    T.BILLER_NOTIFY_STATUS," +
            "    T.BILLER_NOTIFICATION_TIMESTAMP" +
            "    FROM SPS_REPORTING.V_CSUI_APP_MISAPPLIED T";


}