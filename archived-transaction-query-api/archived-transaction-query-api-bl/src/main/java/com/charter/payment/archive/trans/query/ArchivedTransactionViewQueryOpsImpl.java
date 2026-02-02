package com.charter.payment.archive.trans.query;

import com.charter.payment.archive.persist.domain.views.*;
import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.repository.ArchivedPaymentExceptionViewStore;
import com.charter.payment.archive.persist.repository.ArchivedTransactionsViewStore;
import com.charter.payment.archive.persist.resource.AllocationModel;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;
import com.charter.payment.archive.trans.query.handler.ArchivedTransactionQueryOpsFalloutAndAlertingHandler;
import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ArchivedTransactionViewQueryOpsImpl implements ArchivedTransactionViewQueryOps{

    private final ArchivedPaymentExceptionViewStore archivedPaymentExceptionViewStore;
    private final ArchivedTransactionsViewStore archivedTransactionsViewStore;
    private final ArchivedTransactionQueryOpsFalloutAndAlertingHandler falloutAndAlertingHandler;
    private final ServiceConfigPropertyHelperServices configPropertyHelperServices;
    private static final String  SPS_PYMT_EXCN_ALLOWED_TABLE_SOURCES = "sps-view-allowed-table-sources";
    private static final String  SPS_RESEARCH_ALLOWED_TABLE_SOURCES = "cs-ui-research-allowed-table-sources";

    @Autowired
    public ArchivedTransactionViewQueryOpsImpl(ArchivedPaymentExceptionViewStore archivedPaymentExceptionViewStore,
                                               ArchivedTransactionQueryOpsFalloutAndAlertingHandler falloutAndAlertingHandler, ServiceConfigPropertyHelperServices configPropertyHelperServices,
                                               ArchivedTransactionsViewStore archivedTransactionsViewStore) {
        this.archivedPaymentExceptionViewStore = archivedPaymentExceptionViewStore;
        this.archivedTransactionsViewStore = archivedTransactionsViewStore;
        this.falloutAndAlertingHandler = falloutAndAlertingHandler;
        this.configPropertyHelperServices = configPropertyHelperServices;
    }

    @Override
    public List<ArchivedRefundTransaction> retrieveRefundsForTransaction(String transactionId) {
        try {
        return archivedPaymentExceptionViewStore.findRefundTransactions(transactionId, fetchSpsAllowedTableSources(true));
        } catch (Exception e) {
            throw falloutAndAlertingHandler.searchArchivedPaymentTransactionsViewException(e);
        }
    }

    @Override
    public List<ArchivedRefundLog> retrieveRefundLogsForTransaction(String transactionId) {
        try {
            return archivedPaymentExceptionViewStore.findRefundLogsForTransaction(transactionId, fetchSpsAllowedTableSources(true));
        } catch (Exception e) {
            throw falloutAndAlertingHandler.fetchArchivedRefundLogsForTransactionException(e);
        }
    }

    @Override
    public List<ArchivedReturnedTransaction> retrieveReturnsForTransaction(String transactionId) {
        try {
            return archivedPaymentExceptionViewStore.findReturnedTransaction(transactionId, fetchSpsAllowedTableSources(true));
        } catch (Exception e) {
             throw falloutAndAlertingHandler.fetchArchivedRefundTransactionsException(e);
        }
    }

    @Override
    public List<ArchivedRefundTask> fetchArchivedRefundTasks(RefundTaskSearchParams searchParams, RefundTaskSearchType searchType) {
        try{
            searchParams.setSpsAllowedTableSources(fetchSpsAllowedTableSources(false));
            return archivedPaymentExceptionViewStore.fetchRefundTasks(searchParams, searchType);
        }
        catch(Exception e){
            throw falloutAndAlertingHandler.fetchArchivedRefundTasksByStatusException(e);
        }

    }

    @Override
    public List<RefundTasksResource> consolidateRefundTasks(List<RefundTasksResource> refundTasksResources) {
        List<RefundTasksResource> consolidatedRefundTasks = new ArrayList<>();
        List<RefundTasksResource> sanitizedRefundTasksResources = new ArrayList<>();
        List<RefundTasksResource> tasksToBeRemoved = new ArrayList<>();
        if(!ObjectUtils.isEmpty(refundTasksResources)){

            //Step 1 - Remove null objects and refund task resources where transId is null
            sanitizedRefundTasksResources = refundTasksResources.stream()
                    .filter(r-> !ObjectUtils.isEmpty(r))
                    .filter(r-> !ObjectUtils.isEmpty(r.getOriginalDepositTransId()))
                    .collect(Collectors.toList());

            //Step 2 - Get count of occurrences grouped by TransId
            Map<String, Long> groupedByTransId = sanitizedRefundTasksResources.stream()
                    .filter(r-> !ObjectUtils.isEmpty(r))
                    .filter(r-> !ObjectUtils.isEmpty(r.getOriginalDepositTransId()))
                    .collect(Collectors.groupingBy(RefundTasksResource::getOriginalDepositTransId,Collectors.counting()));

            //Step 3 - Get list of TransIds where occurrence > 1
            List<String> transIdsWithMultipleOccurrences = groupedByTransId.entrySet().stream()
                    .filter(e -> e.getValue() > 1)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            //Step 4 - Consolidate the allocation for transactions where the occurrence > 1
            for(String transId : transIdsWithMultipleOccurrences){
                List<RefundTasksResource> tasks = sanitizedRefundTasksResources.stream()
                        .filter(m->m.getOriginalDepositTransId().equalsIgnoreCase(transId))
                        .collect(Collectors.toList());

                if (tasks.isEmpty()) {
                    continue;
                }
                RefundTasksResource consolidatedTask = tasks.get(0);

                boolean matches = tasks.stream().allMatch(t->t.getRefundRequestId().equalsIgnoreCase(consolidatedTask.getRefundRequestId()));

                if(matches){
                    List<AllocationModel> allocationModels = tasks.stream()
                            .map(t->t.getAllocations())
                            .flatMap(List::stream)
                            .distinct()
                            .collect(Collectors.toList());

                    consolidatedTask.setAllocations(new ArrayList<>(allocationModels));
                }

                //Step 5 - Add the consolidated task to the list
                consolidatedRefundTasks.add(consolidatedTask);

                //Step 6 - Remove the original tasks from the list as they are now consolidated
                tasksToBeRemoved.addAll(sanitizedRefundTasksResources.stream()
                        .filter(t -> t.getOriginalDepositTransId().equalsIgnoreCase(consolidatedTask.getOriginalDepositTransId()))
                        .collect(Collectors.toList()));
            }
            sanitizedRefundTasksResources.removeAll(tasksToBeRemoved);
        }

        //Step 7 - Add the remaining refund tasks to consolidated Refund tasks
        consolidatedRefundTasks.addAll(sanitizedRefundTasksResources);

        return consolidatedRefundTasks;
    }

    @Override
    public List<ArchivedMisappliedPayment> fetchArchivedMisappliedPaymentExceptions(String transactionId) {
        try{
            return archivedPaymentExceptionViewStore.fetchArchivedMisappliedPayments(transactionId, fetchSpsAllowedTableSources(true));
        }catch(Exception e)
        {
            throw falloutAndAlertingHandler.fetchArchivedMisappliedPaymentsException(e);
        }
    }

    @Override
    public List<ArchivedChargeback> fetchArchivedChargebacks(String transactionId) {
        try {
            return archivedPaymentExceptionViewStore.fetchArchivedChargebacks(transactionId,fetchSpsAllowedTableSources(true));
        }
        catch(Exception e){
            throw falloutAndAlertingHandler.fetchArchivedChargebackTransactionsException(e);
        }
    }

    @Override
    public List<ArchivedTransaction> searchArchivedPaymentTransactions(ArchivedPaymentTransactionSearch<ArchivedTransaction> searchParameters) {
        try {
            List<String> tblSource = fetchSpsAllowedTableSources(true);
            searchParameters.setSpsAllowedTableSources(tblSource);
            return archivedTransactionsViewStore.fetchTransactions(searchParameters);
        }
        catch(Exception e){
            throw falloutAndAlertingHandler.searchArchivedPaymentTransactionsViewException(e);
        }
    }



    public List<String> fetchSpsAllowedTableSources(boolean isResearch){
        List<String> spsAllowedTableSources = new ArrayList<>();
        try{
            String propertyValue = configPropertyHelperServices
                    .getPropertyValueWithPropertyName(isResearch? SPS_RESEARCH_ALLOWED_TABLE_SOURCES :  SPS_PYMT_EXCN_ALLOWED_TABLE_SOURCES);
            if(propertyValue != null){
                String[] splitValues = StringUtils.split(propertyValue.toUpperCase(), ",");

                if(splitValues != null){
                    spsAllowedTableSources = Arrays.asList(splitValues);
                }
                else{
                    spsAllowedTableSources.add(propertyValue.toUpperCase());
                }
            }
        }
        catch(Exception ex){
            log.error("Error occurred while fetching SPS allowed table sources: ", ex);
        }
        return spsAllowedTableSources;
    }
}
