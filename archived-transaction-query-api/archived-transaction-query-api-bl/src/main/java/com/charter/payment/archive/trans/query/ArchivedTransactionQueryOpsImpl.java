package com.charter.payment.archive.trans.query;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;
import com.charter.payment.archive.persist.repository.ArchivedFDPOTPStore;
import com.charter.payment.archive.persist.repository.ArchivedPaymentExceptionStore;
import com.charter.payment.archive.persist.repository.ArchivedPaymentExceptionViewStore;
import com.charter.payment.archive.persist.repository.ArchivedRecurringStore;
import com.charter.payment.archive.persist.repository.impl.ArchivedFDPOTPRecurringRepositoryCustomImpl;
import com.charter.payment.archive.trans.query.handler.ArchivedTransactionQueryOpsFalloutAndAlertingHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArchivedTransactionQueryOpsImpl implements ArchivedTransactionQueryOps{

    private final ArchivedFDPOTPStore archivedFDPOTPStore;
    private final ArchivedRecurringStore archivedRecurringStore;
    private final ArchivedPaymentExceptionStore archivedPaymentExceptionStore;
    private final ArchivedTransactionQueryOpsFalloutAndAlertingHandler falloutAndAlertingHandler;
    private final ArchivedFDPOTPRecurringRepositoryCustomImpl archivedFDPOTPRecurringRepositoryCustom;

    @Autowired
    public ArchivedTransactionQueryOpsImpl(ArchivedFDPOTPStore archivedFDPOTPStore,
                                           ArchivedRecurringStore archivedRecurringStore, ArchivedPaymentExceptionStore archivedPaymentExceptionStore,
                                           ArchivedTransactionQueryOpsFalloutAndAlertingHandler falloutAndAlertingHandler,
                                           ArchivedFDPOTPRecurringRepositoryCustomImpl archivedFDPOTPRecurringRepositoryCustom,
                                           ArchivedPaymentExceptionViewStore archivedPaymentExceptionViewStore) {
        this.archivedPaymentExceptionStore = archivedPaymentExceptionStore;
        this.falloutAndAlertingHandler = falloutAndAlertingHandler;
        this.archivedFDPOTPRecurringRepositoryCustom = archivedFDPOTPRecurringRepositoryCustom;
        this.archivedFDPOTPStore = archivedFDPOTPStore;
        this.archivedRecurringStore = archivedRecurringStore;
    }

    @Override
    public List<ArchivedChargebackPaymentException> fetchArchivedChargebacks(String transactionId) {
        try{
            return archivedPaymentExceptionStore.fetchArchivedChargebacks(transactionId);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.fetchArchivedChargebackTransactionsException(e);
        }
    }

    @Override
    public List<ArchivedRefundPaymentException> fetchArchivedRefunds(String transactionId) {
        try{
            return archivedPaymentExceptionStore.fetchArchivedRefunds(transactionId);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.fetchArchivedRefundTransactionsException(e);
        }
    }

    @Override
    public ArchivedReturnPaymentException fetchArchivedReturn(String transactionId) {
        try{
            return archivedPaymentExceptionStore.fetchArchivedReturn(transactionId);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.fetchArchivedReturnedTransactionsException(e);
        }
    }

    @Override
    public List<ArchivedMisappliedPaymentException> fetchArchivedMisappliedPaymentExceptions(String transactionId) {
        try{
            return archivedPaymentExceptionStore.fetchArchivedMisappliedPayments(transactionId);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.fetchArchivedMisappliedPaymentsException(e);
        }
    }

    @Override
    public List<ArchivedRefundPaymentException> retrieveRefundsForResultTransactions(List<String> transactionIds) {
        try{
            return archivedPaymentExceptionStore.findRefundsByOriginalDepositTransactionIdIn(transactionIds);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.fetchArchivedRefundPaymentExceptionsList(e);
        }
    }

    @Override
    public List<ArchivedReturnPaymentException> retrieveReturnsForResultTransactions(List<String> transactionIds) {
        try{
            return archivedPaymentExceptionStore.findReturnsByOriginalDepositTransactionIdIn(transactionIds);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.fetchArchivedReturnPaymentExceptionsList(e);
        }
    }

    @Override
    public List<ArchivedChargebackPaymentException> retrieveChargebacksForResultTransactions(List<String> transactionIds) {
        try{
            return archivedPaymentExceptionStore.findChargebacksByOriginalDepositTransactionIdIn(transactionIds);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.fetchArchivedChargebackPaymentExceptionsList(e);
        }
    }

    @Override
    public List<ArchivedMisappliedPaymentException> retrieveMisappliedPaymentsForResultTransactions(List<String> transactionIds) {
        try{
            return archivedPaymentExceptionStore.findMisappliedPaymentsByOriginalDepositTransactionIdIn(transactionIds);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.fetchArchivedMisappliedPaymentsExceptionList(e);
        }

    }

    @Override
    public SearchResult<ArchivedFDPOTPTransaction> searchFDPOTPRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending){
        try {
            return archivedFDPOTPStore.searchRelatedPayments(pageNumber, pageSize, spmId, token, routingNumber, accountNumber, isFailedPending);
        } catch (Exception e) {
            throw falloutAndAlertingHandler.handleRetrieveRelatedPaymentsException(e);
        }
    }

    @Override
    public SearchResult<ArchivedRecurringTransaction> searchRecurringRelatedPayments(int pageNumber, int pageSize, String spmId, String token, String routingNumber, String accountNumber, boolean isFailedPending){
        try {
            return archivedRecurringStore.searchRelatedPayments(pageNumber, pageSize, spmId, token, routingNumber, accountNumber, isFailedPending);
        } catch (Exception e) {
            throw falloutAndAlertingHandler.handleRetrieveRelatedPaymentsException(e);
        }
    }

    @Override
    public SearchResult<ArchivedFDPOTPTransaction> searchArchivedFDPOTPPaymentTransactions(ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> searchParameters) {
        try{
            return archivedFDPOTPStore.fetchFDPOTPTransactionList(searchParameters);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.searchArchivedPaymentTransactionsException(e);
        }
    }

    @Override
    public SearchResult<ArchivedRecurringTransaction> searchArchivedRecurringPaymentTransactions(ArchivedPaymentTransactionSearch<ArchivedRecurringTransaction> searchParameters) {
        try{
            return archivedRecurringStore.fetchRecurringTransactionList(searchParameters);
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.searchArchivedPaymentTransactionsException(e);
        }
    }

    @Override
    public SearchResult<ArchivedFDPOTPRecurringTransaction> searchArchivedFDPOTPRecurringPaymentTransactions(ArchivedPaymentTransactionSearch<ArchivedFDPOTPRecurringTransaction> searchParameters){
        try{
            return archivedFDPOTPRecurringRepositoryCustom.searchArchivedTransactions(searchParameters);
        } catch(Exception e) {
            throw falloutAndAlertingHandler.searchArchivedPaymentTransactionsException(e);
        }
    }

    @Override
    public List<ArchivedMisappliedTask> fetchArchivedMisappliedPaymentsTasks(List<PaymentExceptionStatus> statuses, String userId) {
        List<ArchivedMisappliedTask> consolidatedMisappliedTasks = new ArrayList<>();
        List<ArchivedMisappliedTask> misappliedTasks = archivedPaymentExceptionStore.findMisappliedPaymentsTasks(statuses, userId);
        if(!ObjectUtils.isEmpty(misappliedTasks)){
            List<String> pymtExcnIds = misappliedTasks.stream().map(m->m.getExcnId()).collect(Collectors.toList())
                    .stream().distinct().collect(Collectors.toList());

            for(String excnId : pymtExcnIds){
                Optional<ArchivedMisappliedTask> optionalMyTask1 = misappliedTasks.stream()
                        .filter(m->m.getExcnId().equalsIgnoreCase(excnId))
                        .findFirst();

                if(optionalMyTask1.isPresent()){
                    ArchivedMisappliedTask task = optionalMyTask1.get();
                    consolidatedMisappliedTasks.add(new ArchivedMisappliedTask(task.getOriginalDepositTransId(),
                            task.getExcnId(),task.getTicketNumber(),BigDecimal.ZERO,
                            task.getCreatedAt(),task.getCombinedName(),task.getStatus(),task.getUserId(),task.getPurgeFlag(),
                            task.getSrc(),task.getTotalAmt()));
                }
            }
        }

        return consolidatedMisappliedTasks;
    }

}
