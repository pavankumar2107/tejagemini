package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.AmountQuery;
import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.exception.PersistValidationException;
import com.charter.payment.domain.trans.PaymentTransactionStatus;
import org.hibernate.persister.entity.AbstractEntityPersister;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.charter.payment.archive.persist.repository.impl.QueryBuilderUtils.shouldAdd;

public class OTPQueryBuilder {
    static class SearchCriteria {
        List<String> transactionSearch;
        List<String> otpSearch;
        List<String> mapSearch;
        String amountSearch;
        boolean refundSearch;

        public SearchCriteria(List<String> transactionSearch, List<String> otpSearch, List<String> mapSearch, String amountSearch, boolean refundSearch) {
            this.transactionSearch = transactionSearch;
            this.otpSearch = otpSearch;
            this.mapSearch = mapSearch;
            this.amountSearch = amountSearch;
            this.refundSearch = refundSearch;
        }
    }

    static final String OTPTable = "SPS_REPORTING.T_FDP_OTP_TRANSACTIONS t";
    static final String MAPTable = "SPS_REPORTING.T_MISAPPLIED_PAYMENTS m";
    static final String refundTable = "SPS_REPORTING.T_REFUND_TRANSACTIONS r";

    static final String[] baseTransactionLevelFields = new String[] {
            "t.TRANS_ID",
            "t.PROVIDER_REF_TXN_ID",
            "t.STATUS",
            "t.CHANNEL",
            "t.TERMINAL_ID",
            "t.AGENT_ID",
            "t.CHANNEL_TXN_ID",
            "NULL AS SOURCE_TRANS_ID",
            "NULL AS SOURCE",
            "t.SPM_ID",
            "t.PYMT_METHOD",
            "t.PYMT_TYPE",
            "t.PYMT_METHOD_TYPE",
            "t.FIRST_SIX",
            "t.LAST_FOUR",
            "t.EXPIRY_MONTH",
            "t.EXPIRY_YEAR",
            "t.HOLDERNAME",
            "NULL AS POSTING_STATUS",
            "t.EFFECTIVE_DATE",
            "NULL AS PRE_PROCESS_ERROR",
            "NULL AS RESPONSE_CODE",
            "NULL AS PROVIDER_RESPONSE_CODE",
            "NULL AS REASON_TEXT",
            "t.RECEIPT_TIMESTAMP",
            "NULL AS TRANS_DATE",
            "t.PROCESSED_TIMESTAMP",
            "t.ORDER_NUM",
            "t.CHECK_NUM",
            "t.DEVICE_ID",
            "t.LINE_ID",
            "t.AGENT_ASSIST",
            "t.ID",
            "t.LEVEL2_ID",
            "t.LEVEL3_ID",
            "t.PREPAID",
            "t.RELOADABLE_CARD",
            "t.PINLESS_DEBIT",
            "t.ENHANCED_PROCESSING",
            "t.RETURN",
            "t.CHARGEBACK",
            "t.REFUND",
            "t.MISAPPLIED",
            "t.TRANSACTION_TYPE",
            "t.TRANSACTION_DIVISION",
            "NULL AS CONTENT_FILENAME",
            "t.TOKEN",
            "t.ACCOUNT_NUMBER",
            "t.ROUTING_NUMBER",
            "'FDP_OTP' as DISCRIMINATOR_VALUE",
    };

    static final String otpTransactionFields = String.join(",", baseTransactionLevelFields);

    static final String[] amountFilterFields = new String[]{
            "t.TRANS_ID",
            "SUM(t.AMOUNT) OVER (PARTITION BY t.TRANS_ID) AS TRANSACTION_AMOUNT"
    };

    static final String amountTransactionFields = String.join(",", amountFilterFields);

    static final String[] otpMisappliedFields = new String[]{
            "m.ACCOUNT_NUM_SPC_DVSN_ID",
            "m.OLD_ACCOUNT_NUM",
            "m.OLD_SPC_DVSN_ID",
            "m.OLD_ACCOUNT_ID",
            "m.ACCOUNT_NUM_CHG_DT",
            "m.PYMT_ALLOCATION_ID",
            "NULL AS ACKNOWLEDGED_TIMESTAMP",
            "m.AMOUNT",
            "NULL AS ACCOUNT_ID",
            "m.ACCOUNT_NUM",
            "m.SPC_DVSN_ID",
            "NULL AS SPC_DVSN",
            "NULL AS SPC_ID",
            "NULL AS CVV_RESP",
            "NULL AS AVS_RESP",
            // these items are required to fulfill the data type, but are not used
            "NULL as COMPANY",
            "NULL as STATEMENT_CODE",
            "NULL AS R_CREATED_DATE",
            "NULL AS R_MODIFIED_DATE",
            "NULL AS DEVICEID",
            "NULL AS IPADDRESS",
            "NULL AS DEVICEFINGERPRINT",
            "NULL AS PREFERREDUSERNAME",
            "NULL AS IDENTITYGUID",

    };

    static final String otpMisappliedSelectFields = String.join( ",", otpMisappliedFields );

    static final String[] otpFields = new String[]{
            "t.ACCOUNT_NUM_SPC_DVSN_ID",
            "t.OLD_ACCOUNT_NUM",
            "t.OLD_SPC_DVSN_ID",
            "t.OLD_ACCOUNT_ID",
            "t.ACCOUNT_NUM_CHG_DT",
            "t.PYMT_ALLOCATION_ID",
            "t.ACKNOWLEDGED_TIMESTAMP",
            "t.AMOUNT",
            "t.ACCOUNT_ID",
            "t.ACCOUNT_NUM",
            "t.SPC_DVSN_ID",
            "t.SPC_DVSN",
            "t.SPC_ID",
            "t.CVV_RESP",
            "t.AVS_RESP",
            // these items are required to fulfill the data type, but are not used
            "NULL as COMPANY",
            "NULL as STATEMENT_CODE",
            "NULL AS R_CREATED_DATE",
            "NULL AS R_MODIFIED_DATE",
            "t.DEVICEID",
            "t.IPADDRESS",
            "t.DEVICEFINGERPRINT",
            "t.PREFERREDUSERNAME",
            "t.IDENTITYGUID",
    };

    static final String otpSelectFields = String.join( ",", otpFields );

    static String buildQuery(boolean countResultSet, ArchivedPaymentTransactionSearch<?> searchParameters, AbstractEntityPersister abstractEntityPersister, boolean compositeQuery) {
        SearchCriteria searchCriteria = generateSearchList(searchParameters);

        return
            "WITH OTP_ACCOUNT_LEVEL_FILTER AS ( "
            + buildMAPFilter(searchCriteria)
            + " UNION "
            + buildOTPFilter(searchCriteria)
            + (searchCriteria.amountSearch != null
                ? "), OTP_AMOUNT_FILTER AS ( "
                    + buildAmountFilter(searchCriteria)
                : ""
            )
            + "), OTP_RESULTSET AS ("
            + buildMAPResults(searchCriteria)
            + " UNION "
            + buildOTPResults(searchCriteria)
            + ")"
            + (compositeQuery ? "" : countResultSet ? "SELECT DISTINCT TRANS_ID FROM OTP_RESULTSET" : resultsQuery(searchParameters, abstractEntityPersister))
        ;
    }

    static String buildCCRelatedPaymentsQuery(String spmId, String token, boolean isFailedPending) {

        boolean spmExists = !spmId.equals("null");

        SearchCriteria searchCriteria;
        if(spmExists){
            searchCriteria = generateSearchList(ArchivedPaymentTransactionSearch.builder().spmId(spmId).token(token)
                    .invertStatus(isFailedPending).statusList(Arrays.asList(PaymentTransactionStatus.COMPLETE)).build());
        }
        else {

            searchCriteria = generateSearchList(ArchivedPaymentTransactionSearch.builder().token(token)
                    .invertStatus(isFailedPending).statusList(Arrays.asList(PaymentTransactionStatus.COMPLETE)).build());
        }

        String otp_account_filter =  "WITH OTP_ACCOUNT_LEVEL_FILTER AS ( "
                + OTPQueryBuilder.buildMAPFilter(searchCriteria)
                + " UNION "
                + OTPQueryBuilder.buildOTPFilter(searchCriteria)
                + "),";

        String otpMisappliedQueryString = "SELECT " + OTPQueryBuilder.otpTransactionFields + ", " + OTPQueryBuilder.otpMisappliedSelectFields +
                " FROM SPS_REPORTING.T_FDP_OTP_TRANSACTIONS T, SPS_REPORTING.T_MISAPPLIED_PAYMENTS M, OTP_ACCOUNT_LEVEL_FILTER O" +
                " where T.TRANS_ID=M.TRANS_ID AND T.MISAPPLIED='Y'" +
                " AND T.TRANS_ID=O.TRANS_ID" +
                " AND T.token = :token" +
                (isFailedPending ? " and T.status != 'COMPLETE' " : " and T.status = 'COMPLETE' ") +
                (spmExists ? " and t.spm_id = :spmId ": "");

        String UNION = " UNION ";

        String otpQueryString = QueryStringConstants.ARCHIVED_FDP_OTP_QUERY +
                ", OTP_ACCOUNT_LEVEL_FILTER O" +
                " where O.TRANS_ID = T.TRANS_ID AND T.token = :token" +
                (isFailedPending ? " and T.status != 'COMPLETE' " : " and T.status = 'COMPLETE' ") +
                (spmExists ? "and t.spm_id = :spmId ": "");

        String FDP_OTP_EFT_Query =  "CC_RELATED_PAYMENTS as (" +
                otpMisappliedQueryString + UNION + otpQueryString + ")" +
                "SELECT * FROM CC_RELATED_PAYMENTS ORDER BY RECEIPT_TIMESTAMP DESC";

        return otp_account_filter + FDP_OTP_EFT_Query;
    }

    static String buildEFTRelatedPaymentsQuery(String spmId, String accountNumber, String routingNumber, boolean isFailedPending) {

        boolean spmExists = !spmId.equals("null");

        SearchCriteria searchCriteria;
        if(spmExists){
            searchCriteria = generateSearchList(ArchivedPaymentTransactionSearch.builder().spmId(spmId).accountNumber(accountNumber)
                    .routingNumber(routingNumber).invertStatus(isFailedPending).statusList(Arrays.asList(PaymentTransactionStatus.COMPLETE)).build());
        }else {
            searchCriteria = generateSearchList(ArchivedPaymentTransactionSearch.builder().accountNumber(accountNumber)
                    .routingNumber(routingNumber).invertStatus(isFailedPending).statusList(Arrays.asList(PaymentTransactionStatus.COMPLETE)).build());
        }

        String otp_account_filter =  "WITH OTP_ACCOUNT_LEVEL_FILTER AS ( "
                + OTPQueryBuilder.buildMAPFilter(searchCriteria)
                + " UNION "
                + OTPQueryBuilder.buildOTPFilter(searchCriteria)
                + "),";

        String otpMisappliedQueryString = "SELECT " + OTPQueryBuilder.otpTransactionFields + ", " + OTPQueryBuilder.otpMisappliedSelectFields +
                " FROM SPS_REPORTING.T_FDP_OTP_TRANSACTIONS T, SPS_REPORTING.T_MISAPPLIED_PAYMENTS M, OTP_ACCOUNT_LEVEL_FILTER O" +
                " where T.TRANS_ID=M.TRANS_ID AND T.MISAPPLIED='Y'" +
                " AND T.TRANS_ID=O.TRANS_ID" +
                " AND ((T.account_number = :accountNumber and T.routing_number = :routingNumber)" +
                (spmExists ? " OR t.spm_id = :spmId)": ")") +
                (isFailedPending ? " and T.status != 'COMPLETE' " : " and T.status = 'COMPLETE' ");

        String UNION = " UNION ";

        String otpQueryString = QueryStringConstants.ARCHIVED_FDP_OTP_QUERY +
                ", OTP_ACCOUNT_LEVEL_FILTER O" +
                " where O.TRANS_ID = T.TRANS_ID " +
                " AND ((T.account_number = :accountNumber and T.routing_number = :routingNumber)" +
                (spmExists ? " OR T.spm_id = :spmId)": ")") +
                (isFailedPending ? " and T.status != 'COMPLETE' " : " and T.status = 'COMPLETE' ");

        String FDP_OTP_EFT_Query =  "EFT_RELATED_PAYMENTS as (" +
                otpMisappliedQueryString + UNION + otpQueryString + ")" +
                "SELECT * FROM EFT_RELATED_PAYMENTS ORDER BY RECEIPT_TIMESTAMP DESC";

        return otp_account_filter + FDP_OTP_EFT_Query;
    }

    static String buildAmountFilter(SearchCriteria searchCriteria){
        return "SELECT * FROM ("
                    + "SELECT "
                    + amountTransactionFields
                    + " FROM OTP_ACCOUNT_LEVEL_FILTER o, "
                    + OTPTable
                    + " WHERE o.TRANS_ID = t.TRANS_ID"
                + ") WHERE " + searchCriteria.amountSearch;
    }

    static String buildMAPResults(SearchCriteria searchCriteria){
        String mapJoinCondition = "WHERE o.TRANS_ID = m.TRANS_ID AND o.TRANS_ID = t.TRANS_ID";
        String amountTable = "";

        if( searchCriteria.amountSearch != null ){
            amountTable = ", OTP_AMOUNT_FILTER a";
            mapJoinCondition += " AND a.TRANS_ID = m.TRANS_ID";
        }

        return "SELECT "
                + otpTransactionFields
                + ","
                + otpMisappliedSelectFields
                + " FROM OTP_ACCOUNT_LEVEL_FILTER o, "
                + MAPTable
                + ","
                + OTPTable
                + amountTable
                + " " + mapJoinCondition;
    }

    static String buildOTPFilter(SearchCriteria searchCriteria){
        String conditions = String.join(" AND ", searchCriteria.otpSearch);
        String transactionConditions = String.join(" AND ", searchCriteria.transactionSearch);

        if( searchCriteria.refundSearch ){
            if( conditions.isEmpty() ){
                conditions = " r.ORIG_TRANS_ID = T.TRANS_ID ";
            }else {
                conditions += " AND r.ORIG_TRANS_ID = T.TRANS_ID ";
            }
        }

        if( !conditions.isEmpty() && !transactionConditions.isEmpty() ){
            transactionConditions = " AND " + transactionConditions;
        }

        return "SELECT DISTINCT t.TRANS_ID FROM "
                + OTPTable + (searchCriteria.refundSearch ? ", " + refundTable : "")
                + " WHERE"
                + (!conditions.isEmpty() ? " " + conditions : "")
                + (!transactionConditions.isEmpty() ? " " + transactionConditions : "");
    }

    static String buildMAPFilter(SearchCriteria searchCriteria){
        String conditions = String.join(" AND ", searchCriteria.mapSearch);
        String transactionConditions = String.join(" AND ", searchCriteria.transactionSearch);

        if( searchCriteria.refundSearch ){
            conditions += (conditions.isEmpty() ? "" : " AND ") + " r.ORIG_TRANS_ID = T.TRANS_ID ";
        }

        return "SELECT DISTINCT m.TRANS_ID FROM "
                + MAPTable
                + ","
                + OTPTable + (searchCriteria.refundSearch ? ", " + refundTable : "")
                + " WHERE t.MISAPPLIED = 'Y' AND t.TRANS_ID = m.TRANS_ID"
                + (!conditions.isEmpty() ? " AND " + conditions : "")
                + (!transactionConditions.isEmpty() ? " AND " + transactionConditions : "");
    }

    static String buildOTPResults(SearchCriteria searchCriteria){
        String otpJoinCondition = " WHERE o.TRANS_ID = t.TRANS_ID";

        String amountTable = "";

        if( searchCriteria.amountSearch != null ){
            amountTable = ", OTP_AMOUNT_FILTER a";
            otpJoinCondition += " AND a.TRANS_ID = t.TRANS_ID";
        }

        return "SELECT "
                + otpTransactionFields
                + ","
                + otpSelectFields
                + " FROM OTP_ACCOUNT_LEVEL_FILTER o, "
                + OTPTable
                + amountTable
                + " " + otpJoinCondition;
    }

    static SearchCriteria generateSearchList(ArchivedPaymentTransactionSearch<?> searchParameters) {
        List<String> mapSearchFields = new ArrayList<>();
        List<String> otpSearchFields = new ArrayList<>();
        List<String> transactionSearchFields = new ArrayList<>();
        String amountSearchField = null;
        boolean refundSearchField = false;

        if( shouldAdd(searchParameters.getSpcDivisionIds()) ) {
            otpSearchFields.add("t.SPC_DVSN_ID " + (searchParameters.isInvertSpcDivision() ? "NOT IN :spcDivisionIds " : "IN :spcDivisionIds "));
            mapSearchFields.add("m.SPC_DVSN_ID " + (searchParameters.isInvertSpcDivision() ? "NOT IN :spcDivisionIds " : "IN :spcDivisionIds "));
        }

        if( shouldAdd(searchParameters.getBillingAccountNumber()) ) {
            otpSearchFields.add("t.ACCOUNT_NUM = :accountNumber");
            mapSearchFields.add("m.ACCOUNT_NUM = :accountNumber");
        }

        if( shouldAdd(searchParameters.getMinDateTime())) {
            transactionSearchFields.add("t.RECEIPT_TIMESTAMP >= :minDateTime");
        }

        if( shouldAdd(searchParameters.getMaxDateTime())) {
            transactionSearchFields.add("t.RECEIPT_TIMESTAMP <= :maxDateTime");
        }

        if( shouldAdd(searchParameters.getProviderRefTransId())){
            transactionSearchFields.add( "t.PROVIDER_REF_TXN_ID = :providerRefTxnId" );
        }

        if( shouldAdd(searchParameters.getFirstSix())) {
            transactionSearchFields.add("t.FIRST_SIX = :firstSix");
        }

        if( shouldAdd(searchParameters.getLastFour())){
            transactionSearchFields.add( "t.LAST_FOUR = :lastFour" );
        }

        if( shouldAdd(searchParameters.getStatusList()) ){
            transactionSearchFields.add("t.STATUS " + (Boolean.TRUE.equals(searchParameters.getInvertStatus()) ? "NOT IN" : "IN") + " :statusList");
        }

        if( shouldAdd(searchParameters.getSpsTransId()) ){
            transactionSearchFields.add("t.TRANS_ID = :transId");
        }

        if( shouldAdd(searchParameters.getPmTypes()) ){
            transactionSearchFields.add("(t.PYMT_METHOD in :pymtMethods " + (shouldAdd(searchParameters.isPmTypesIncludeEmpty()) ? "OR t.PYMT_METHOD is null" : "") + ")");
        }

        if( shouldAdd(searchParameters.getRefundTransId()) ) {
            refundSearchField = true;
            transactionSearchFields.add( "r.TRANS_ID = :refundTransId" );
        }

        if( shouldAdd(searchParameters.getAmountQuery()) ) {
            AmountQuery.AmountType amountType = searchParameters.getAmountQuery().getAmountType();
            if (amountType == AmountQuery.AmountType.BETWEEN) {
                amountSearchField = "TRANSACTION_AMOUNT BETWEEN :minAmount AND :maxAmount";
            } else if (amountType == AmountQuery.AmountType.GREATER_THAN) {
                amountSearchField = "TRANSACTION_AMOUNT > :minAmount";
            } else if (amountType == AmountQuery.AmountType.LESS_THAN) {
                amountSearchField = "TRANSACTION_AMOUNT < :maxAmount";
            } else if (amountType == AmountQuery.AmountType.EQUAL) {
                amountSearchField = "TRANSACTION_AMOUNT = :amount";
            } else {
                throw new PersistValidationException("Unknown AmountType: " + searchParameters.getAmountQuery().getAmountType());
            }
        }

        if(shouldAdd(searchParameters.getAccountNumber())){
            transactionSearchFields.add( "t.ACCOUNT_NUMBER = :accountNumber" );
        }

        if(shouldAdd(searchParameters.getRoutingNumber())){
            transactionSearchFields.add( "t.ROUTING_NUMBER = :routingNumber" );
        }

        if(shouldAdd(searchParameters.getToken())){
            transactionSearchFields.add( "t.TOKEN = :token" );
        }

        if(shouldAdd(searchParameters.getSpmId()) && !searchParameters.getSpmId().equals("null")){
            transactionSearchFields.add( "t.SPM_ID = :spmId" );
        }

        return new SearchCriteria(
                transactionSearchFields, otpSearchFields, mapSearchFields, amountSearchField, refundSearchField
        );
    }

    static String resultsQuery( ArchivedPaymentTransactionSearch<?> searchParameters, AbstractEntityPersister abstractEntityPersister ){
        int minRownum = searchParameters.getPageSize() * (searchParameters.getPageNumber() - 1) + 1;
        int maxRownum = searchParameters.getPageSize() * searchParameters.getPageNumber();

        String additionalSelect = searchParameters.getSort() != null
            ? ", " + String.join(
                ",",
                searchParameters.getSort().keySet().stream().map(
                        key -> String.join(
                                ",",
                                Arrays.stream(abstractEntityPersister.getPropertyColumnNames(key)).toArray(String[]::new)
                        )
                ).toArray(String[]::new))
            : ""
        ;

        String orderBy = searchParameters.getSort() != null
            ? " ORDER BY " + String.join(
                ",",
                searchParameters.getSort().entrySet().stream().map(
                        orderPair -> String.join(
                                ",",
                                Arrays.stream(abstractEntityPersister.getPropertyColumnNames(orderPair.getKey()))
                                        .map(column -> column + " " + orderPair.getValue()).toArray(String[]::new)
                        )
                ).toArray(String[]::new)
            )
            : ""
        ;

        return ", UNIQUE_TXN_IDS_SORTED AS ("
            + " SELECT DISTINCT TRANS_ID"
            + additionalSelect
            + " FROM OTP_RESULTSET"
            + orderBy
                + " ), PAGINATED AS ("
                + "SELECT * FROM ("
                + " SELECT TRANS_ID, ROWNUM rnum FROM UNIQUE_TXN_IDS_SORTED WHERE"
                + " ROWNUM <= " + maxRownum
                + ") WHERE rnum >= " + minRownum
            + " ) SELECT r.* FROM OTP_RESULTSET r, PAGINATED p WHERE r.TRANS_ID = p.TRANS_ID"
            + " ORDER BY p.rnum";
    }
}
