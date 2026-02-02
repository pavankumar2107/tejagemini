package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.AmountQuery;
import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.exception.PersistValidationException;
import com.charter.payment.domain.trans.PaymentTransactionStatus;
import org.hibernate.persister.entity.AbstractEntityPersister;
import org.springframework.util.ObjectUtils;

import java.util.*;

import static com.charter.payment.archive.persist.repository.impl.QueryBuilderUtils.incompleteStatuses;
import static com.charter.payment.archive.persist.repository.impl.QueryBuilderUtils.shouldAdd;

public class RecurringQueryBuilder {
    static class SearchCriteria {
        List<String> transactionSearch;
        List<String> recurringSearch;
        List<String> mapSearch;
        boolean refundSearch;

        public SearchCriteria(List<String> transactionSearch, List<String> recurringSearch, List<String> mapSearch, boolean refundSearch) {
            this.transactionSearch = transactionSearch;
            this.recurringSearch = recurringSearch;
            this.mapSearch = mapSearch;
            this.refundSearch = refundSearch;
        }
    }

    static final String recurringTable = "SPS_REPORTING.T_RECURRING_TRANSACTIONS t";
    static final String MAPTable = "SPS_REPORTING.T_MISAPPLIED_PAYMENTS m";
    static final String refundTable = "SPS_REPORTING.T_REFUND_TRANSACTIONS r";

    static final String[] baseTransactionLevelFields = new String[] {
            "t.TRANS_ID",
            "NULL as PROVIDER_REF_TXN_ID",
            "NULL as STATUS",
            "NULL as CHANNEL",
            "NULL as TERMINAL_ID",
            "NULL as AGENT_ID",
            "NULL as CHANNEL_TXN_ID",
            "t.SOURCE_TRANS_ID",
            "t.SOURCE",
            "t.SPM_ID",
            "t.PYMT_METHOD",
            "t.PYMT_TYPE",
            "t.PYMT_METHOD_TYPE",
            "t.FIRST_SIX",
            "t.LAST_FOUR",
            "t.EXPIRY_MONTH",
            "t.EXPIRY_YEAR",
            "t.HOLDERNAME",
            "t.POSTING_STATUS",
            "null as EFFECTIVE_DATE",
            "t.PRE_PROCESS_ERROR",
            "t.RESPONSE_CODE",
            "t.PROVIDER_RESPONSE_CODE",
            "t.REASON_TEXT",
            "t.RECEIPT_TIMESTAMP",
            "t.TRANS_DATE",
            "t.PROCESSED_TIMESTAMP",
            "null as ORDER_NUM",
            "null as CHECK_NUM",
            "null as DEVICE_ID",
            "null as LINE_ID",
            "null as AGENT_ASSIST",
            "null as ID",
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
            "NULL as TRANSACTION_TYPE",
            "NULL as TRANSACTION_DIVISION",
            "t.CONTENT_FILENAME",
            "t.TOKEN",
            "t.ACCOUNT_NUMBER",
            "t.ROUTING_NUMBER",
            "'RECURRING' as DISCRIMINATOR_VALUE",
    };

    static final String recurringTransactionFields = String.join(",", baseTransactionLevelFields);

    static final String[] recurringMisappliedFields = new String[]{
            "m.ACCOUNT_NUM_SPC_DVSN_ID",
            "m.OLD_ACCOUNT_NUM",
            "m.OLD_SPC_DVSN_ID",
            "m.OLD_ACCOUNT_ID",
            "m.ACCOUNT_NUM_CHG_DT",
            "NULL as PYMT_ALLOCATION_ID",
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

    static final String recurringMisappliedSelectFields = String.join( ",", recurringMisappliedFields);

    static final String[] recurringFields = new String[]{
            "t.ACCOUNT_NUM_SPC_DVSN_ID",
            "t.OLD_ACCOUNT_NUM",
            "t.OLD_SPC_DVSN_ID",
            "t.OLD_ACCOUNT_ID",
            "t.ACCOUNT_NUM_CHG_DT",
            "NULL as PYMT_ALLOCATION_ID",
            "NULL AS ACKNOWLEDGED_TIMESTAMP",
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
            "NULL AS DEVICEID",
            "NULL AS IPADDRESS",
            "NULL AS DEVICEFINGERPRINT",
            "NULL AS PREFERREDUSERNAME",
            "NULL AS IDENTITYGUID",
    };

    static final String recurringSelectFields = String.join( ",", recurringFields);

    static String buildQuery(boolean countResultSet, ArchivedPaymentTransactionSearch<?> searchParameters, AbstractEntityPersister abstractEntityPersister, boolean compositeQuery) {
        SearchCriteria searchCriteria = generateSearchList(searchParameters);

        String sql = "";

        if (searchCriteria != null){
            sql = "WITH RECURRING_ACCOUNT_LEVEL_FILTER AS ( "
                + buildMAPFilter(searchCriteria)
                + " UNION "
                + buildRecurringFilter(searchCriteria)
                + "), RECURRING_RESULTSET AS ("
                + buildMAPResults()
                + " UNION "
                + buildRecurringResults()
                + ")"
                + (compositeQuery ? "" : countResultSet ? "SELECT DISTINCT TRANS_ID FROM RECURRING_RESULTSET" : resultsQuery(searchParameters, abstractEntityPersister));
        }

        return sql;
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
                + recurringTable + (searchCriteria.refundSearch ? ", " + refundTable : "")
                + " WHERE t.MISAPPLIED = 'Y' AND t.TRANS_ID = m.TRANS_ID"
                + (!conditions.isEmpty() ? " AND " + conditions : "")
                + (!transactionConditions.isEmpty() ? " AND " + transactionConditions : "");
    }

    static String buildMAPResults(){
        String mapJoinCondition = "WHERE r.TRANS_ID = m.TRANS_ID AND r.TRANS_ID = t.TRANS_ID";

        return "SELECT "
                + recurringTransactionFields
                + ","
                + recurringMisappliedSelectFields
                + " FROM RECURRING_ACCOUNT_LEVEL_FILTER r, "
                + MAPTable
                + ","
                + recurringTable
                + " " + mapJoinCondition;
    }

    static String buildRecurringFilter(SearchCriteria searchCriteria){
        String conditions = String.join(" AND ", searchCriteria.recurringSearch);
        String transactionConditions = String.join(" AND ", searchCriteria.transactionSearch);

        if( searchCriteria.refundSearch ){
            if( conditions.isEmpty() ){
                conditions = " r.ORIG_TRANS_ID = T.TRANS_ID ";
            }else {
                conditions += " AND r.ORIG_TRANS_ID = T.TRANS_ID ";
            }
        }

        return "SELECT DISTINCT t.TRANS_ID FROM "
                + recurringTable + (searchCriteria.refundSearch ? ", " + refundTable : "")
                + " WHERE 1=1 "
                + (!conditions.isEmpty() ? " AND " + conditions : "")
                + (!transactionConditions.isEmpty() ? " AND " + transactionConditions : "");
    }

    static String buildRecurringResults(){
        String recurringJoinCondition = "WHERE r.TRANS_ID = t.TRANS_ID";

        return "SELECT "
                + recurringTransactionFields
                + ","
                + recurringSelectFields
                + " FROM RECURRING_ACCOUNT_LEVEL_FILTER r, "
                + recurringTable
                + " " + recurringJoinCondition;
    }

    static SearchCriteria generateSearchList(ArchivedPaymentTransactionSearch<?> searchParameters) {
        List<String> mapSearchFields = new ArrayList<>();
        List<String> recurringSearchFields = new ArrayList<>();
        List<String> transactionSearchFields = new ArrayList<>();
        boolean refundSearchField = false;

        if( shouldAdd(searchParameters.getProviderRefTransId()) && shouldAdd(searchParameters.getSpsTransId()) ){
            if(Objects.equals(searchParameters.getProviderRefTransId(), searchParameters.getSpsTransId())){
                transactionSearchFields.add("t.TRANS_ID = :transId");
            }else {
                return null;
            }
        }else if( shouldAdd(searchParameters.getProviderRefTransId())){
            transactionSearchFields.add( "t.TRANS_ID = :providerRefTxnId" );
        }else if( shouldAdd(searchParameters.getSpsTransId()) ){
            transactionSearchFields.add("t.TRANS_ID = :transId");
        }

        if( shouldAdd(searchParameters.getStatusList()) ) {
            boolean includeIncomplete = !Collections.disjoint(searchParameters.getStatusList(), incompleteStatuses());
            boolean includeComplete = searchParameters.getStatusList().contains(PaymentTransactionStatus.COMPLETE);
            boolean includeFailed = searchParameters.getStatusList().contains(PaymentTransactionStatus.COMPLETE_ERROR);

            if (Boolean.TRUE.equals(searchParameters.getInvertStatus())) {
                includeIncomplete = !includeIncomplete;
                includeComplete = !includeComplete;
                includeFailed = !includeFailed;

            }

            // all
            if (includeComplete && includeIncomplete && includeFailed) {
                // no extra where clause necessary, return all results
            } else if (includeComplete && includeIncomplete) {
                // complete and incomplete
                transactionSearchFields.add("(T.RESPONSE_CODE = 'SUCCESS' OR T.RESPONSE_CODE is null)");
            } else if (includeComplete && includeFailed) {
                // complete and failed
                transactionSearchFields.add("(" +
                        "(T.RESPONSE_CODE != 'SUCCESS' AND T.RESPONSE_CODE is not null)" +
                        ")");
            } else if (includeIncomplete && includeFailed) {
                // incomplete and failed
                transactionSearchFields.add("(T.RESPONSE_CODE != 'SUCCESS')");
            } else if (includeComplete) {
                // complete only
                transactionSearchFields.add("T.RESPONSE_CODE = 'SUCCESS'");
            } else if (includeIncomplete) {
                // incomplete only
                transactionSearchFields.add("T.RESPONSE_CODE is null");
            } else if (includeFailed) {
                // failed only
                transactionSearchFields.add("T.RESPONSE_CODE != 'SUCCESS' AND T.RESPONSE_CODE is not null");
            } else {
                // cancelled, or a status we don't know -- return no results
                return null;
            }
        }

        if( shouldAdd(searchParameters.getSpcDivisionIds()) ) {
            recurringSearchFields.add("t.SPC_DVSN_ID " + (searchParameters.isInvertSpcDivision() ? "NOT IN :spcDivisionIds " : "IN :spcDivisionIds "));
            mapSearchFields.add("m.SPC_DVSN_ID " + (searchParameters.isInvertSpcDivision() ? "NOT IN :spcDivisionIds " : "IN :spcDivisionIds "));
        }

        if( shouldAdd(searchParameters.getBillingAccountNumber()) ) {
            recurringSearchFields.add("t.ACCOUNT_NUM = :accountNumber");
            mapSearchFields.add("m.ACCOUNT_NUM = :accountNumber");
        }

        if( shouldAdd(searchParameters.getMinDateTime())) {
            transactionSearchFields.add("t.RECEIPT_TIMESTAMP >= :minDateTime");
        }

        if( shouldAdd(searchParameters.getMaxDateTime())) {
            transactionSearchFields.add("t.RECEIPT_TIMESTAMP <= :maxDateTime");
        }

        if( shouldAdd(searchParameters.getFirstSix())) {
            transactionSearchFields.add("t.FIRST_SIX = :firstSix");
        }

        if( shouldAdd(searchParameters.getLastFour())){
            transactionSearchFields.add( "t.LAST_FOUR = :lastFour" );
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
                transactionSearchFields.add( "t.AMOUNT BETWEEN :minAmount AND :maxAmount" );
            } else if (amountType == AmountQuery.AmountType.GREATER_THAN) {
                transactionSearchFields.add( "t.AMOUNT > :minAmount" );
            } else if (amountType == AmountQuery.AmountType.LESS_THAN) {
                transactionSearchFields.add( "t.AMOUNT < :maxAmount" );
            } else if (amountType == AmountQuery.AmountType.EQUAL) {
                transactionSearchFields.add( "t.AMOUNT = :amount" );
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
                transactionSearchFields, recurringSearchFields, mapSearchFields, refundSearchField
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
            + " FROM RECURRING_RESULTSET"
            + orderBy
                + " ), PAGINATED AS ("
                + "SELECT * FROM ("
                + " SELECT TRANS_ID, ROWNUM rnum FROM UNIQUE_TXN_IDS_SORTED WHERE"
                + " ROWNUM <= " + maxRownum
                + ") WHERE rnum >= " + minRownum
            + " ) SELECT r.* FROM RECURRING_RESULTSET r, PAGINATED p WHERE r.TRANS_ID = p.TRANS_ID ORDER BY p.rnum";
    }

    static String buildCCRelatedPaymentsQuery(String spmId, String token, boolean isFailedPending) {

        boolean spmExists = !spmId.equals("null");

        SearchCriteria searchCriteria;
        if(spmExists){
            searchCriteria = generateSearchList(ArchivedPaymentTransactionSearch.builder().spmId(null).token(token).build());
        }
        else{
            searchCriteria = generateSearchList(ArchivedPaymentTransactionSearch.builder().token(token).build());
        }

        String statusString = (isFailedPending ? " AND T.RESPONSE_CODE != 'SUCCESS' " :
                " AND T.RESPONSE_CODE = 'SUCCESS' ");

        String recurring_account_filter =  "WITH RECURRING_ACCOUNT_LEVEL_FILTER AS ( "
                + RecurringQueryBuilder.buildMAPFilter(searchCriteria) + statusString
                + " UNION "
                + RecurringQueryBuilder.buildRecurringFilter(searchCriteria) + statusString
                + "),";

        String recurringMisappliedQueryString = "SELECT " + RecurringQueryBuilder.recurringTransactionFields + ", " + RecurringQueryBuilder.recurringMisappliedSelectFields +
                " FROM SPS_REPORTING.T_RECURRING_TRANSACTIONS T, SPS_REPORTING.T_MISAPPLIED_PAYMENTS M, RECURRING_ACCOUNT_LEVEL_FILTER R" +
                " where T.TRANS_ID = M.TRANS_ID AND T.MISAPPLIED = 'Y'" +
                " AND T.TRANS_ID = R.TRANS_ID" +
                statusString +
                " AND T.token = :token" +
                (spmExists ? " AND t.spm_id = :spmId ": "") ;

        String UNION = " UNION ";

        String recurringString = QueryStringConstants.ARCHVIED_RECURRING_QUERY +
                ", RECURRING_ACCOUNT_LEVEL_FILTER R" +
                " where T.TRANS_ID = R.TRANS_ID AND T.token = :token " +
                statusString +
                (spmExists ? " and T.spm_id = :spmId ": "");

        String RECURRING_CC_Query =  "RECURRING_CC_RELATED_PAYMENTS as (" +
                recurringMisappliedQueryString + UNION + recurringString + ")" +
                "SELECT * FROM RECURRING_CC_RELATED_PAYMENTS ORDER BY RECEIPT_TIMESTAMP DESC";

        return recurring_account_filter + RECURRING_CC_Query;
    }

    static String buildEFTRelatedPaymentsQuery(String spmId, String accountNumber, String routingNumber, boolean isFailedPending) {

        boolean spmExists = !spmId.equals("null");

        SearchCriteria searchCriteria;
        if(spmExists)
        {
            searchCriteria = generateSearchList(ArchivedPaymentTransactionSearch.builder().spmId(spmId).accountNumber(accountNumber)
                    .routingNumber(routingNumber).build());
        }else {
            searchCriteria = generateSearchList(ArchivedPaymentTransactionSearch.builder().accountNumber(accountNumber)
                    .routingNumber(routingNumber).build());
        }

        String statusString = (isFailedPending ? " AND T.RESPONSE_CODE != 'SUCCESS' " :
                " AND T.RESPONSE_CODE = 'SUCCESS' ");

        String recurring_account_filter =  "WITH RECURRING_ACCOUNT_LEVEL_FILTER AS ( "
                + RecurringQueryBuilder.buildMAPFilter(searchCriteria) + statusString
                + " UNION "
                + RecurringQueryBuilder.buildRecurringFilter(searchCriteria) + statusString
                + "),";

        String recurringMisappliedQueryString = "SELECT " + RecurringQueryBuilder.recurringTransactionFields + ", " + RecurringQueryBuilder.recurringMisappliedSelectFields +
                " FROM SPS_REPORTING.T_RECURRING_TRANSACTIONS T, SPS_REPORTING.T_MISAPPLIED_PAYMENTS M, RECURRING_ACCOUNT_LEVEL_FILTER R" +
                " where T.TRANS_ID = M.TRANS_ID AND T.MISAPPLIED = 'Y'" +
                " AND T.TRANS_ID = R.TRANS_ID" +
                " AND ((T.account_number = :accountNumber and T.routing_number = :routingNumber)" +
                (spmExists ? " OR t.spm_id = :spmId)": ")") +
                 statusString ;

        String UNION = " UNION ";

        String recurringString = QueryStringConstants.ARCHVIED_RECURRING_QUERY +
                ", RECURRING_ACCOUNT_LEVEL_FILTER R" +
                " where T.TRANS_ID = R.TRANS_ID " +
                " AND ((T.account_number = :accountNumber and T.routing_number = :routingNumber)" +
                (spmExists ? " OR T.spm_id = :spmId)": ")") +
                statusString;

        String RECURRING_EFT_Query =  "RECURRING_EFT_RELATED_PAYMENTS as (" +
                recurringMisappliedQueryString + UNION + recurringString + ")" +
                "SELECT * FROM RECURRING_EFT_RELATED_PAYMENTS ORDER BY RECEIPT_TIMESTAMP DESC";

        return recurring_account_filter + RECURRING_EFT_Query;
    }
}
