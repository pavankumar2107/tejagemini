package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.repository.ArchivedFDPOTPRepositoryCustom;
import com.charter.payment.domain.trans.PaymentTransactionStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

import org.hibernate.SessionFactory;
import org.hibernate.metamodel.spi.MetamodelImplementor;
import org.hibernate.persister.entity.AbstractEntityPersister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

import static com.charter.payment.archive.persist.repository.impl.QueryBuilderUtils.shouldAdd;
import static org.springframework.util.ObjectUtils.isEmpty;

@Transactional(transactionManager = "atp-transaction-manager")
public class ArchivedFDPOTPRepositoryCustomImpl implements ArchivedFDPOTPRepositoryCustom {

    private final Logger logger = LoggerFactory.getLogger(ArchivedFDPOTPRepositoryCustomImpl.class);

    @PersistenceContext(unitName = "atp-persistence") //Change this in Config class
    private EntityManager entityManager;

    public SearchResult<ArchivedFDPOTPTransaction> searchFDPOTPArchivedTransactions(ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> searchParameters) {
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

        List<ArchivedFDPOTPTransaction> results = (List<ArchivedFDPOTPTransaction>)searchQuery.getResultList();
        if (totalResults == null) {
            totalResults = (long) results.size();
        }

        return searchParameters.finish(totalResults, results);
    }

    @Override
    public SearchResult<ArchivedFDPOTPTransaction> findRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending) {
        if(!isEmpty(token)){
            return getCCRelatedPayments(pageNumber, pageSize, spmId, token, isFailedPending);
        }
        else {
            return getEFTRelatedPayments(pageNumber, pageSize, spmId, routingNumber, accountNumber, isFailedPending);
        }
    }

    private SearchResult<ArchivedFDPOTPTransaction> getCCRelatedPayments(int pageNumber, int pageSize, String spmId, String token, boolean isFailedPending) {
        int offset = paginationOffset(pageNumber, pageSize);
        long startTime = System.currentTimeMillis();
        boolean spmExists = !spmId.equals("null");
        String otpCCRelatedQueryString = OTPQueryBuilder.buildCCRelatedPaymentsQuery(spmId, token, isFailedPending);

        Query query = entityManager.createNativeQuery(otpCCRelatedQueryString, ArchivedFDPOTPTransaction.class);
        query.setParameter("token", token);
        if(spmExists) query.setParameter("spmId", spmId);
        query.setParameter("statusList",List.of(PaymentTransactionStatus.COMPLETE.getTypeValue()));
        query.setFirstResult(offset).setMaxResults(pageSize);
        List<ArchivedFDPOTPTransaction> archivedTransactions = (List<ArchivedFDPOTPTransaction>)query.getResultList();
        String accNum = "";
        String routNum = "";
        //Long count = getQueryCount(pageNumber, pageSize, otpQueryString, token, accNum, routNum, spmId);
        Long count = (long) archivedTransactions.size();

        return new SearchResult<>(UUID.randomUUID(), true, pageNumber, pageSize, count, (System.currentTimeMillis() - startTime) / 1000f, archivedTransactions);

    }

    private SearchResult<ArchivedFDPOTPTransaction> getEFTRelatedPayments(int pageNumber, int pageSize, String spmId, String routingNumber, String accountNumber, boolean isFailedPending) {
        int offset = paginationOffset(pageNumber, pageSize);
        long startTime = System.currentTimeMillis();
        boolean spmExists = !spmId.equals("null");
        String otpEFTRelatedQueryString = OTPQueryBuilder.buildEFTRelatedPaymentsQuery(spmId, accountNumber, routingNumber, isFailedPending);

        Query query = entityManager.createNativeQuery(otpEFTRelatedQueryString, ArchivedFDPOTPTransaction.class);
        query.setParameter("accountNumber", accountNumber);
        query.setParameter("routingNumber", routingNumber);
        if(spmExists) query.setParameter("spmId", spmId);
        query.setParameter("statusList",List.of(PaymentTransactionStatus.COMPLETE.getTypeValue()));
        query.setFirstResult(offset).setMaxResults(pageSize);
        List<ArchivedFDPOTPTransaction> archivedTransactions = query.getResultList();
        String token = "";

        //Long count = getQueryCount(pageNumber,pageSize,otpQueryString, token, accountNumber, routingNumber, spmId);
        Long count = (long) archivedTransactions.size();

        return new SearchResult<>(UUID.randomUUID(), true, pageNumber, pageSize, count, (System.currentTimeMillis() - startTime) / 1000f, archivedTransactions);
    }

    private Long getQueryCount(int pageNumber, int pageSize, String baseQueryString, String token, String accountNumber, String routingNumber, String spmId) {
        int offset = paginationOffset(pageNumber, pageSize);
        Query countQuery = entityManager.createNativeQuery("select count(DISTINCT id) from (" + baseQueryString + ")" );
        countQuery.setFirstResult(offset).setMaxResults(pageSize);
        if(!token.equals("")){
            countQuery.setParameter("token", token);
        }
        else {
            countQuery.setParameter("accountNumber", accountNumber);
            countQuery.setParameter("routingNumber", routingNumber);
        }
        if(!spmId.equals("null")) countQuery.setParameter("spmId", spmId);
        return ((BigDecimal) countQuery.getSingleResult()).longValue();
    }

    private Query buildSearchQuery(boolean countResultSet, ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> sp) {
        AbstractEntityPersister abstractEntityPersister = ((AbstractEntityPersister)((MetamodelImplementor) entityManager.getEntityManagerFactory().unwrap(
                SessionFactory.class).getMetamodel()).entityPersister(ArchivedFDPOTPTransaction.class));

        // setting paginate to true here will not affect counted results
        String sql = OTPQueryBuilder.buildQuery(countResultSet, sp, abstractEntityPersister, false);
        Query query;

        // sum(c) needed because it changes the returning data type from long to BigDecimal
        if (countResultSet) {
            sql = "SELECT SUM(c) FROM (SELECT COUNT(*) as c FROM (" + sql + "))";
            query = setQueryParams(
                entityManager.createNativeQuery(sql), sp);
        } else {
            query = setQueryParams(entityManager.createNativeQuery(sql, ArchivedFDPOTPTransaction.class), sp);
        }

        return query;
    }

    private Query setQueryParams(Query query, ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> sp)
    {
        final boolean addSpc = shouldAdd(sp.getSpcDivisionIds()),
                addBan = shouldAdd(sp.getBillingAccountNumber()),
                addAmount = shouldAdd(sp.getAmountQuery()),
                addMinDateTime = shouldAdd(sp.getMinDateTime()),
                addMaxDateTime = shouldAdd(sp.getMaxDateTime()),
                addProviderRefTransId = shouldAdd(sp.getProviderRefTransId()),
                addFirstSix = shouldAdd(sp.getFirstSix()),
                addLastFour = shouldAdd(sp.getLastFour()),
                addStatus = shouldAdd(sp.getStatusList()),
                addTransId = shouldAdd(sp.getSpsTransId()),
                addPymtMethod = shouldAdd(sp.getPmTypes()),
                addRefund = shouldAdd(sp.getRefundTransId()),
                //Related Payment parameters
                addAccountNumber = shouldAdd(sp.getAccountNumber()),
                addRoutingNumber = shouldAdd(sp.getRoutingNumber()),
                addToken = shouldAdd(sp.getToken()),
                addSpmId = shouldAdd(sp.getSpmId());
                //Related Payment parameters

        ArchivedTransactionType archivedTransactionType = sp.getArchivedTransactionType();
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
        if (addStatus && (archivedTransactionType == ArchivedTransactionType.FDP_OTP||
                archivedTransactionType == ArchivedTransactionType.ALL))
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

        if(addAccountNumber)
           query.setParameter("accountNumber",sp.getAccountNumber());
        if(addRoutingNumber)
            query.setParameter("routingNumber",sp.getRoutingNumber());
        if(addToken)
            query.setParameter("token",sp.getToken());
        if(addSpmId)
            query.setParameter("spmId",sp.getSpmId());

        return query;
    }

    private Long countMatchingTransactions(ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> sp) {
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

    private List<PaymentTransactionStatus> incompleteStatuses() {
        return Arrays.asList(
                PaymentTransactionStatus.PENDING,
                PaymentTransactionStatus.AUTHORIZED,
                PaymentTransactionStatus.PENDING_CHILDREN,
                PaymentTransactionStatus.SUBMITTED,
                PaymentTransactionStatus.PROVIDER,
                PaymentTransactionStatus.SUBMITTING
        );
    }
}