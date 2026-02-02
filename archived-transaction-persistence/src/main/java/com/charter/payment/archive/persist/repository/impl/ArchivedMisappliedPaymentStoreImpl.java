package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.ArchivedMisappliedPaymentException;
import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedPayment;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;
import com.charter.payment.archive.persist.repository.ArchivedMisappliedPaymentStore;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

@Component
@Transactional(transactionManager = "atp-transaction-manager")
public class ArchivedMisappliedPaymentStoreImpl implements ArchivedMisappliedPaymentStore {

    @PersistenceContext(unitName = "atp-persistence")
    private EntityManager entityManager;

    public ArchivedMisappliedPaymentStoreImpl() {
    }

    @Override
    public List<ArchivedMisappliedTask> fetchMisappliedPaymentsTasks(List<PaymentExceptionStatus> statuses, String userId) {
        Query query = entityManager.createNativeQuery(buildSearchQuery(userId), ArchivedMisappliedTask.class);

        query.setParameter("status",
                statuses.stream().map(Enum::toString).collect(Collectors.toList()));
        if(userId!=null){
            query.setParameter("userId", userId);
        }
        List<ArchivedMisappliedTask> archivedMisappliedTasks = (List<ArchivedMisappliedTask>) query.getResultList();
        return archivedMisappliedTasks;
    }

    @Override
    public List<ArchivedMisappliedPayment> fetchArchivedMisappliedPaymentsById(String transactionId, List<String> allowedTblSources) {
        StoredProcedureQuery query = entityManager.createNamedStoredProcedureQuery("SP_GET_MISAPPLIED_TXN_DATA");
        query.setParameter("in_tbl_source", !ObjectUtils.isEmpty(allowedTblSources)
        ? String.join("," ,allowedTblSources) : null);
        query.setParameter("in_trans_id", transactionId);
        List<ArchivedMisappliedPayment> archivedMisappliedPaymentExceptions = (List<ArchivedMisappliedPayment>) query.getResultList();
        return archivedMisappliedPaymentExceptions;
    }

    static String buildSearchQuery(String userId){
        String misappliedMyTaskQueryStr = QueryStringConstants.ARCHIVED_MISAPPLIED_TASK +
                                        " WHERE T.AMOUNT > 0 " +    //Adding t.amount > 0 since reporting schema has both credit and debit entries
                                        "AND T.STATUS in (:status) ";

        if(userId != null) {
            misappliedMyTaskQueryStr += " AND user_id = :userId";
        }
        return misappliedMyTaskQueryStr;
    }

    static String buildTransIdSearchQuery() {
        return QueryStringConstants.ARCHIVED_MISAPPLIED_PAYMENTS +
                                             "  WHERE T.TRANS_ID = :transId" +
                                             "  AND T.PYMT_ALLOCATION_ID IS NOT NULL";
    }
}
