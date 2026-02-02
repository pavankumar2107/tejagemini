package com.charter.payment.archive.trans.query.api.controller;

import com.charter.error.handle.EndpointErrorHandling;
import com.charter.logging.aspect.EndpointLogging;
import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedPayment;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;
import com.charter.payment.archive.persist.resource.MisappliedPaymentTasksResource;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOps;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.MisappliedPaymentRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsMapper;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapper;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@RestController
@EndpointLogging
@EndpointErrorHandling(exception = Exception.class)
@RequestMapping("archived-transaction-query/v2/payment-exceptions")
public class ArchivedMisappliedPaymentExceptionsController {

    private final ArchivedTransactionQueryOps archivedTransactionQueryOps;

    private final ArchivedPaymentExceptionsMapper archivedPaymentExceptionsMapper;

    private final ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;
    private final ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps;
    private final ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper;

    public ArchivedMisappliedPaymentExceptionsController(ArchivedTransactionQueryOps archivedTransactionQueryOps, ArchivedPaymentExceptionsMapper archivedPaymentExceptionsMapper, ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler,
                                                         ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps,
                                                         ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper) {
        this.archivedTransactionQueryOps = archivedTransactionQueryOps;
        this.archivedPaymentExceptionsMapper = archivedPaymentExceptionsMapper;
        this.falloutAndAlertingHandler = falloutAndAlertingHandler;
        this.archivedTransactionViewQueryOps = archivedTransactionViewQueryOps;
        this.archivedPaymentExceptionsViewMapper = archivedPaymentExceptionsViewMapper;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Misapplied payments for a given userId and status", description = "")
    @GetMapping("/misapplied-payments/my-tasks")
    @ResponseBody
    public List<MisappliedPaymentTasksResource> fetchMisappliedPaymentsByUserId(@RequestHeader(value = "userId",required = true) String userId,
                                                                                @RequestHeader(value = "statuses", required = true) List<PaymentExceptionStatus> statuses)
    {
        List<MisappliedPaymentTasksResource> misappliedMyTasksResourceList = null;
        List<ArchivedMisappliedTask> misappliedMyTasks = null;
        try{
            misappliedMyTasks = archivedTransactionQueryOps.fetchArchivedMisappliedPaymentsTasks(statuses, userId);
            misappliedMyTasksResourceList =  archivedPaymentExceptionsMapper.mapArchivedMisappliedPaymentsTaskListToMisappliedPaymentsTasksResourceList(misappliedMyTasks);
        }catch (Exception ex) {
            log.error("Error occurred while fetching Archived Misapplied Payment Tasks with userID:{} and statuses:{}",userId, statuses, ex);
            throw falloutAndAlertingHandler.handleFetchArchivedMisappliedPaymentTaskError(misappliedMyTasks, ex);
        }
        return misappliedMyTasksResourceList;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Misapplied payments for a given status", description = "")
    @GetMapping("/misapplied-payments/pending-approvals")
    @ResponseBody
    public List<MisappliedPaymentTasksResource> fetchMisappliedPaymentsByStatus(@RequestHeader(value = "statuses", required = true) List<PaymentExceptionStatus> statuses)
    {
        List<MisappliedPaymentTasksResource> misappliedTasksResourceList = null;
        List<ArchivedMisappliedTask> misappliedTasksByStatus = null;
        try{
            misappliedTasksByStatus = archivedTransactionQueryOps.fetchArchivedMisappliedPaymentsTasks(statuses, null);
            misappliedTasksResourceList =  archivedPaymentExceptionsMapper.mapArchivedMisappliedPaymentsTaskListToMisappliedPaymentsTasksResourceList(misappliedTasksByStatus);
        }catch (Exception ex) {
            log.error("Error occurred while fetching Archived Misapplied Payment Tasks with statuses:{}", statuses, ex);
            throw falloutAndAlertingHandler.handleFetchArchivedMisappliedPaymentTaskError(misappliedTasksByStatus, ex);
        }
        return misappliedTasksResourceList;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Misapplied payments for a given transaction Id", description = "")
    @GetMapping("/misapplied-payments/{transId}")
    @ResponseBody
    public List<MisappliedPaymentRequestResource> fetchMisappliedPaymentTransactions(@PathVariable String transId)
    {
        List<ArchivedMisappliedPayment> misappliedPaymentExceptions = null;
        List<MisappliedPaymentRequestResource> misappliedPaymentRequestResources = null;
        try{
            misappliedPaymentExceptions = archivedTransactionViewQueryOps.fetchArchivedMisappliedPaymentExceptions(transId);
            misappliedPaymentRequestResources = archivedPaymentExceptionsViewMapper.mapArchivedMisappliedPaymentsToMisappliedPaymentRequestResources(misappliedPaymentExceptions);
        }catch (Exception ex) {
            log.error("Error occurred while fetching misapplied payment data", ex);
            throw falloutAndAlertingHandler.handleArchivedMisappliedPaymentDTRMappingError(misappliedPaymentExceptions, ex);
        }
        return misappliedPaymentRequestResources;
    }
}