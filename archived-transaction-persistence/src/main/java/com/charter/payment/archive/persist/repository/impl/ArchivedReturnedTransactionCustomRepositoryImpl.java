package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.views.ArchivedReturnedTransaction;
import com.charter.payment.archive.persist.repository.ArchivedReturnedTransactionCustomRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.StoredProcedureQuery;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.List;
@Component
@Transactional(transactionManager = "atp-transaction-manager")
@NoArgsConstructor
public class ArchivedReturnedTransactionCustomRepositoryImpl implements ArchivedReturnedTransactionCustomRepository {
    @PersistenceContext(unitName = "atp-persistence")
    private EntityManager entityManager;
    @Override
    public List<ArchivedReturnedTransaction> fetchReturnedTransactions(String originalTransactionId, List<String> allowedTblSources) {
        StoredProcedureQuery query = entityManager.createNamedStoredProcedureQuery("SP_GET_RETURN_TXN_DATA");
        query.setParameter("in_tbl_source", !ObjectUtils.isEmpty(allowedTblSources) ? String.join(",", allowedTblSources) : null);
        query.setParameter("in_trans_id", originalTransactionId);
        query.execute();
        List<ArchivedReturnedTransaction> archivedReturnedTransactions = (List<ArchivedReturnedTransaction>) query.getResultList();
        return archivedReturnedTransactions;
    }

}
