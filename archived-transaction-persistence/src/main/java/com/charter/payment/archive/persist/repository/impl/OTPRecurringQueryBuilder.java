package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import org.hibernate.persister.entity.AbstractEntityPersister;
import org.springframework.util.ObjectUtils;

import java.util.Arrays;

public class OTPRecurringQueryBuilder {
    static String buildQuery(boolean countResultSet, ArchivedPaymentTransactionSearch<?> searchParameters, AbstractEntityPersister abstractEntityPersister) {
        String sql;

        String otpSQL = OTPQueryBuilder.buildQuery(countResultSet, searchParameters, abstractEntityPersister, true);

        // need to remove the first 4 characters to get rid of the "WITH" part of the query
        String recurringSQL = RecurringQueryBuilder.buildQuery(countResultSet, searchParameters, abstractEntityPersister, true);

        // this indicates a query that would return 0 results do to issues with the search criteria
        if(ObjectUtils.isEmpty(recurringSQL)){
            sql = "";
        }else {
            sql = otpSQL + "," + recurringSQL.substring(4)
                    + (countResultSet ? countResults() : resultsQuery(searchParameters, abstractEntityPersister));
        }

        return sql;
    }

    static String countResults(){
        // can UNION ALL here as the results should be unique
        return " SELECT DISTINCT TRANS_ID FROM OTP_RESULTSET UNION ALL SELECT DISTINCT TRANS_ID FROM RECURRING_RESULTSET";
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
                // can UNION ALL here as the results should be unique
            + " FROM OTP_RESULTSET UNION ALL SELECT DISTINCT TRANS_ID"
            + additionalSelect
            + " FROM RECURRING_RESULTSET"
            + orderBy
                + " ), PAGINATED AS ("
                + "SELECT * FROM ("
                + " SELECT TRANS_ID, ROWNUM rnum " + additionalSelect + " FROM UNIQUE_TXN_IDS_SORTED WHERE"
                + " ROWNUM <= " + maxRownum
                + " " + orderBy
                + ") WHERE rnum >= " + minRownum + " " + orderBy
            + " ), RESULTSET AS ( "
                + "SELECT r.* FROM OTP_RESULTSET r, PAGINATED p WHERE r.TRANS_ID = p.TRANS_ID UNION SELECT r.* FROM RECURRING_RESULTSET r, PAGINATED p WHERE r.TRANS_ID = p.TRANS_ID "
            + " ) SELECT * FROM RESULTSET " + orderBy;
    }
}
