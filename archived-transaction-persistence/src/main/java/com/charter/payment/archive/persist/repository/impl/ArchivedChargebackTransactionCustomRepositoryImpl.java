package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.views.ArchivedChargeback;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
import com.charter.payment.archive.persist.repository.ArchivedChargebackTransactionCustomRepository;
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
public class ArchivedChargebackTransactionCustomRepositoryImpl implements ArchivedChargebackTransactionCustomRepository {

    @PersistenceContext(unitName = "atp-persistence")
    private EntityManager entityManager;

    @Override
    public List<ArchivedChargeback> fetchChargebackTransactions(String transactionId, List<String> tblSources) {
        StoredProcedureQuery query = entityManager.createNamedStoredProcedureQuery("SP_GET_CHARGEBACK_TXN_DATA");
        query.setParameter("in_tbl_source", !ObjectUtils.isEmpty(tblSources) ? String.join(",", tblSources) : null);
        query.setParameter("in_trans_id", transactionId);
        query.execute();

        List<ArchivedChargeback> archivedChargebackTransactions = (List<ArchivedChargeback>) query.getResultList();
        return archivedChargebackTransactions;
    }
}
