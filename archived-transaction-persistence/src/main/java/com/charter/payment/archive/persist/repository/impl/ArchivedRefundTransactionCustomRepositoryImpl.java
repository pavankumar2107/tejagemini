package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.views.ArchivedRefundLog;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTask;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
import com.charter.payment.archive.persist.repository.ArchivedRefundTransactionCustomRepository;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

@Component
@Transactional(transactionManager = "atp-transaction-manager")
@NoArgsConstructor
public class ArchivedRefundTransactionCustomRepositoryImpl implements ArchivedRefundTransactionCustomRepository {

    @PersistenceContext(unitName = "atp-persistence")
    private EntityManager entityManager;

    @Override
    public List<ArchivedRefundTransaction> fetchRefundTransactions(String originalTransactionId, List<String> allowedTblSources) {
        try{
            StoredProcedureQuery refundTransactionQuery = this.entityManager.createNamedStoredProcedureQuery("sp_get_refund_txn_data");

            refundTransactionQuery.setParameter("in_trans_id", originalTransactionId);
            refundTransactionQuery.setParameter("in_tbl_source",
                    !ObjectUtils.isEmpty(allowedTblSources) && !allowedTblSources.isEmpty()?String.join(",", allowedTblSources):null);

            boolean hasResults = refundTransactionQuery.execute();
            if (!hasResults) {
                return List.of();
            }

            return (List<ArchivedRefundTransaction>) refundTransactionQuery.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Error executing stored procedure SP_GET_REFUND_TXN_DATA", e);
        }
    }

    @Override
    public List<ArchivedRefundLog> fetchRefundLogsForTransaction(String originalTransactionId, List<String> allowedTblSources) {
        try{
            StoredProcedureQuery refundLogQuery = this.entityManager.createNamedStoredProcedureQuery("sp_get_refund_txn_log_data");

            refundLogQuery.setParameter("in_trans_id", originalTransactionId);
            refundLogQuery.setParameter("in_tbl_source",
                    !ObjectUtils.isEmpty(allowedTblSources) && !allowedTblSources.isEmpty()?String.join(",", allowedTblSources):null);

            boolean hasResults = refundLogQuery.execute();
            if (!hasResults) {
                return List.of();
            }

            return (List<ArchivedRefundLog>) refundLogQuery.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Error executing stored procedure SP_GET_REFUND_TXN_LOG_DATA", e);
        }
    }

    static String buildSearchQuery(){
        String refundTransactionsQueryStr = QueryStringConstants.ARCHIVED_REFUND_TRANSACTIONS +
                /* the view has refunds from enterprise refund api, which are not displayed in UI.
                below search criteria filters out those refunds.
                 */
                " WHERE T.REFUND_REQUEST_EXCEPTION_ID IS NOT NULL " +
                "AND T.ORIG_TRANS_ID = (:transactionId) ";

        return refundTransactionsQueryStr;
    }

    @Override
    public List<ArchivedRefundTask> fetchRefundTasks(RefundTaskSearchParams refundTaskParams, RefundTaskSearchType searchType) {
        try {
            StoredProcedureQuery query = this.entityManager.createNamedStoredProcedureQuery("SP_GET_REFUND_SEARCH_DATA");

            query.setParameter("in_tbl_source", !ObjectUtils.isEmpty(refundTaskParams.getSpsAllowedTableSources())
                    ? String.join("," ,refundTaskParams.getSpsAllowedTableSources()) : null);
            query.setParameter("in_statuses", !ObjectUtils.isEmpty(refundTaskParams.getStatuses())
                    ? String.join("," ,refundTaskParams.getStatuses().stream().map(Enum::toString).collect(Collectors.toList())) : null);
            query.setParameter("in_reversal_statuses", !ObjectUtils.isEmpty(refundTaskParams.getReversalStatuses())
                    ? String.join("," ,refundTaskParams.getReversalStatuses().stream().map(Enum::toString).collect(Collectors.toList())) : null);
            query.setParameter("in_spc_dvsn_id",ObjectUtils.isEmpty(refundTaskParams.getInvert()) ? null : refundTaskParams.getInvert() ? null : String.join(",",refundTaskParams.getSpcDivisionNumbers()));
            query.setParameter("in_resolved", !ObjectUtils.isEmpty(refundTaskParams.getResolved())
                    ? (refundTaskParams.getResolved() ? "1" : "0") : null);
            query.setParameter("in_handled_externally", !ObjectUtils.isEmpty(refundTaskParams.getHandledExternally())
                    ? String.valueOf(refundTaskParams.getHandledExternally()): null);
            query.setParameter("in_user_id",refundTaskParams.getUserId());
            query.setParameter("in_ref_att_statuses",null);

            if(searchType.equals(RefundTaskSearchType.MY_TASKS)) {
                query.setParameter("in_action",RefundTaskSearchType.MY_TASKS.toString());
            }
            else if(searchType.equals(RefundTaskSearchType.PENDING_APPROVAL)) {
                query.setParameter("in_action",RefundTaskSearchType.PENDING_APPROVAL.toString());
            }
            else if(searchType.equals(RefundTaskSearchType.EXCEPTIONS)) {
                query.setParameter("in_action",RefundTaskSearchType.EXCEPTIONS.toString());
                query.setParameter("in_ref_att_statuses", "COMPLETE_ERROR");
            }

            boolean hasResults = query.execute();
            if (!hasResults) {
                return List.of();
            }

            return (List<ArchivedRefundTask>) query.getResultList();
        } catch (Exception e) {
            throw new RuntimeException("Error executing stored procedure SP_GET_REFUND_SEARCH_DATA", e);
        }
    }
}
