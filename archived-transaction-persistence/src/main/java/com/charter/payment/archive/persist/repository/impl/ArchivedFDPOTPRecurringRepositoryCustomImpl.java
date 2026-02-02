package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.repository.ArchivedPaymentRepositoryCustom;
import org.hibernate.SessionFactory;
import org.hibernate.metamodel.spi.MetamodelImplementor;
import org.hibernate.persister.entity.AbstractEntityPersister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static com.charter.payment.archive.persist.mapper.mapArchivedTransactionResultToEntityType.mapArchivedPaymentTransactionResultToEntityType;
import static com.charter.payment.archive.persist.repository.impl.QueryBuilderUtils.shouldAdd;

@Component
public class ArchivedFDPOTPRecurringRepositoryCustomImpl implements ArchivedPaymentRepositoryCustom<ArchivedFDPOTPRecurringTransaction> {

    private final Logger logger = LoggerFactory.getLogger(ArchivedFDPOTPRecurringRepositoryCustomImpl.class);

    @PersistenceContext(unitName = "atp-persistence") //Change this in Config class
    private EntityManager entityManager;

    public SearchResult<ArchivedFDPOTPRecurringTransaction> searchArchivedTransactions(ArchivedPaymentTransactionSearch<ArchivedFDPOTPRecurringTransaction> searchParameters) {
        Long totalResults = null;
        searchParameters.begin();

        final Query searchQuery = buildSearchQuery(false, searchParameters);
        if (searchQuery == null) {
            return searchParameters.finish(0L, new ArrayList<>());
        }

        if (searchParameters.isPaginated()) {
            totalResults = countMatchingTransactions(searchParameters);

            int offset = paginationOffset(searchParameters.getPageNumber(), searchParameters.getPageSize());
            if (offset > totalResults) {
                return searchParameters.finish(totalResults, new ArrayList<>()); // Past the last page
            }
        }

        List<ArchivedFDPOTPRecurringTransaction> results = mapArchivedPaymentTransactionResultToEntityType((List<Object[]>)searchQuery.getResultList());
        if (totalResults == null) {
            totalResults = (long) results.size();
        }

        return searchParameters.finish(totalResults, results);
    }

    // Not yet implemented
    public SearchResult<ArchivedFDPOTPRecurringTransaction> findRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber){
        return null;
    }

    private Query buildSearchQuery(boolean countResultSet, ArchivedPaymentTransactionSearch<ArchivedFDPOTPRecurringTransaction> sp) {
        // Between FDP/OTP and Recurring, the sortable columns should be the same, so it is fine to use one over the other for retrieving the column names
        AbstractEntityPersister abstractEntityPersister = ((AbstractEntityPersister)((MetamodelImplementor) entityManager.getEntityManagerFactory().unwrap(
                SessionFactory.class).getMetamodel()).entityPersister(ArchivedFDPOTPTransaction.class));

        // paginate setting does not affect count resultset query
        String sql = OTPRecurringQueryBuilder.buildQuery(countResultSet, sp, abstractEntityPersister);
        if (ObjectUtils.isEmpty(sql)) {
            return null;
        }

        Query query;

        // sum(c) needed because it changes the returning data type from long to BigDecimal
        if (countResultSet) {
            sql = "SELECT SUM(c) FROM (SELECT COUNT(*) as c FROM (" + sql + "))";
            query = setQueryParams(entityManager.createNativeQuery(sql), sp);
        } else {
            query = setQueryParams(entityManager.createNativeQuery(sql), sp);
        }

        return query;
    }

    private Query setQueryParams(Query query, ArchivedPaymentTransactionSearch<ArchivedFDPOTPRecurringTransaction> sp)
    {
        final boolean addSpc = shouldAdd(sp.getSpcDivisionIds()),
                addBan = shouldAdd(sp.getBillingAccountNumber()),
                addAmount = shouldAdd(sp.getAmountQuery()),
                addMinDateTime = shouldAdd(sp.getMinDateTime()),
                addMaxDateTime = shouldAdd(sp.getMaxDateTime()),
                addFirstSix = shouldAdd(sp.getFirstSix()),
                addLastFour = shouldAdd(sp.getLastFour()),
                addStatus = shouldAdd(sp.getStatusList()),
                addTransId = shouldAdd(sp.getSpsTransId()),
                addPymtMethod = shouldAdd(sp.getPmTypes()),
                addRefund = shouldAdd(sp.getRefundTransId());

        AmountQuery amountQuery = sp.getAmountQuery();

        if(addSpc)
            query.setParameter("spcDivisionIds", sp.getSpcDivisionIds());
        if(addBan)
            query.setParameter("accountNumber", sp.getBillingAccountNumber());
        if(addPymtMethod)
            query.setParameter("pymtMethods", sp.getPmTypes().stream().map(s -> mapPaymentType(s.toString())).collect(Collectors.toList()));
        if(addLastFour)
            query.setParameter("lastFour", sp.getLastFour());
        if(addFirstSix)
            query.setParameter("firstSix", sp.getFirstSix());
        if (addMinDateTime)
            query.setParameter("minDateTime", sp.getMinDateTime().toInstant(ZoneOffset.UTC));
        if (addMaxDateTime)
            query.setParameter("maxDateTime", sp.getMaxDateTime().toInstant(ZoneOffset.UTC));
        if (addTransId)
            query.setParameter("transId", sp.getSpsTransId());
        if (addStatus)
            query.setParameter("statusList", sp.getStatusList().stream().map(Enum::toString).collect(Collectors.toList()));
        if(addRefund)
            query.setParameter("refundTransId", sp.getRefundTransId());

        if (addAmount) {
            AmountQuery.AmountType amountType = amountQuery.getAmountType();
            if (amountType.hasMin())
                query.setParameter("minAmount", amountQuery.getAmount1());
            if (amountType.hasMax())
                query.setParameter("maxAmount", amountQuery.getAmount2());
            if (amountType.hasEqual())
                query.setParameter("amount", amountQuery.getAmount1());
        }

        try {
            query.getParameter("providerRefTxnId");
            query.setParameter("providerRefTxnId", sp.getProviderRefTransId());
        } catch (IllegalArgumentException ex) {
            // suppress -- this just means the above parameter has not been added
        }

        return query;
    }

    private Long countMatchingTransactions(ArchivedPaymentTransactionSearch<ArchivedFDPOTPRecurringTransaction> sp) {
        BigDecimal sum = (BigDecimal)buildSearchQuery(true, sp).getSingleResult();
        return sum.longValue();
    }

    private int paginationOffset(int pageNumber, int pageSize) {
        return pageNumber <= 1 ? 0 : (pageNumber - 1) * pageSize;
    }

    //This method is used to convert paymentMethodType from EFT,CC to EFT,CARD
    private String mapPaymentType(String paymentType){
        return paymentType.equalsIgnoreCase(PaymentMethodType.EFT.toString()) ? paymentType : "CARD";
    }
}