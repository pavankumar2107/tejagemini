package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.ArchivedTransaction;
import com.charter.payment.archive.persist.repository.ArchivedTransactionViewCustomRepository;
import com.charter.payment.domain.trans.PaymentTransactionStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

@Component
@Transactional(
        transactionManager = "atp-transaction-manager"
)
public class ArchivedTransactionViewCustomRepositoryImpl implements ArchivedTransactionViewCustomRepository {

    @PersistenceContext(unitName = "atp-persistence")
    private EntityManager entityManager;

    static boolean shouldAdd(Object o) {
        return !isEmpty(o);
    }

    @Override
    public List<ArchivedTransaction> fetchTransactions(ArchivedPaymentTransactionSearch<ArchivedTransaction> sp) {


        StoredProcedureQuery query = entityManager.createNamedStoredProcedureQuery("SP_GET_TXN_DATA");
        /* Mandatory in_tbl_source, in_action */

        /*in_tbl_source -[ORIGINAL,REPORTING] */
        query.setParameter("in_tbl_source", !ObjectUtils.isEmpty(sp.getSpsAllowedTableSources()) ? String.join(",", sp.getSpsAllowedTableSources()) : null);
                /* in_action takes values [COMPLETE,NOT_COMPLETE] */
        if (sp.getStatusList() != null && sp.getStatusList().contains(PaymentTransactionStatus.COMPLETE)) {
            if (sp.getInvertStatus()) {
                query.setParameter("in_action", "NOT_COMPLETE");
            } else {
                query.setParameter("in_action", "COMPLETE");
            }
            /* if in_action is COMPLETE then the in_status has to be null. As 'in_status' is to select specific status for failed/pending transactions. */
            query.setParameter("in_status", null);
        } else {
            query.setParameter("in_action", "NOT_COMPLETE");
            query.setParameter("in_status", sp.getStatusList() !=null && !ObjectUtils.isEmpty(sp.getStatusList()) ? sp.getStatusList().stream().map(PaymentTransactionStatus::getTypeValue).collect(Collectors.joining(",")) : null);
        }


        query.setParameter("in_refund_trans_id", sp.getRefundTransId());
        query.setParameter("in_trans_id", sp.getSpsTransId());
        query.setParameter("in_prov_ref_trans_id", sp.getProviderRefTransId());


        query.setParameter("in_token", sp.getToken());
        query.setParameter("in_eft_acct_num", sp.getAccountNumber());
        query.setParameter("in_eft_routing_num", sp.getRoutingNumber());
        /* in_spc_dvsn_id value NULL implies not in RCH.001 */
        if (shouldAdd(sp.getSpcDivisionIds()) && !sp.isInvertSpcDivision()) {
            query.setParameter("in_spc_dvsn_id", sp.getSpcDivisionIds() != null && !sp.getSpcDivisionIds().isEmpty() ? sp.getSpcDivisionIds().get(0) : null);
        } else {
            query.setParameter("in_spc_dvsn_id", null);
        }
        if (shouldAdd(sp.getSpsTransId()) || shouldAdd(sp.getProviderRefTransId()) || shouldAdd(sp.getToken()) ||
                shouldAdd(sp.getAccountNumber()) || shouldAdd(sp.getRoutingNumber())) {
            query.setParameter("in_acct_num", null);
            query.setParameter("in_amt_from", null);
            query.setParameter("in_amt_to", null);
            query.setParameter("in_from_ts", null);
            query.setParameter("in_to_ts", null);
            query.setParameter("in_first_six", null);
            query.setParameter("in_last_four", null);
            query.setParameter("in_pymt_type", null);
            query.setParameter("in_pymt_method", null);
        } else {
            query.setParameter("in_acct_num", sp.getBillingAccountNumber());
            query.setParameter("in_amt_from", (sp.getAmountQuery() != null) ? sp.getAmountQuery().getAmount1() : null);
            query.setParameter("in_amt_to", (sp.getAmountQuery() != null) ? sp.getAmountQuery().getAmount2() : null);
            query.setParameter("in_from_ts", sp.getMinDateTime());
            query.setParameter("in_to_ts", sp.getMaxDateTime());
            query.setParameter("in_first_six", sp.getFirstSix());
            query.setParameter("in_last_four", sp.getLastFour());

            /* in_pymt_type -[RECURRING,NOT_RECURRING,NULL] : NULL-fetches all type */
            if (ArchivedTransactionType.RECURRING.equals(sp.getArchivedTransactionType())) {
                query.setParameter("in_pymt_type", "RECURRING");
            } else if (ArchivedTransactionType.FDP_OTP.equals(sp.getArchivedTransactionType())) {
                query.setParameter("in_pymt_type", "NOT_RECURRING");
            } else {
                query.setParameter("in_pymt_type", null);
            }

            /*in_pymt_method  - [EFT,CARD,NULL]  : NULL fetches all pymt_methods */
            if (sp.getPmTypes() != null && sp.getPmTypes().size() == 1 && sp.getPmTypes().contains(PaymentMethodType.CC) ) {
                query.setParameter("in_pymt_method", "CARD");
            } else if (sp.getPmTypes() != null && sp.getPmTypes().size() == 1 && sp.getPmTypes().contains(PaymentMethodType.EFT)) {
                query.setParameter("in_pymt_method", "EFT");
            } else {
                query.setParameter("in_pymt_method", null);
            }

        }
        query.execute();
        List<ArchivedTransaction> archivedTransactions = (List<ArchivedTransaction>) query.getResultList();
        return archivedTransactions;
    }

}
