package com.charter.payment.archive.trans.query.api.controller;

import com.charter.error.handle.EndpointErrorHandling;
import com.charter.logging.aspect.EndpointLogging;
import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundLog;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTask;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.RefundRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.RequestLogResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapper;
import com.charter.payment.common.exception.SystemException;
import com.charter.payment.common.exception.ValidationException;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@EndpointLogging
@EndpointErrorHandling(exception = Exception.class)
@RequestMapping("archived-transaction-query/v2/payment-exceptions")
public class ArchivedRefundsExceptionsViewController {

    private final ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps;
    private final ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper;
    private final ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;

    @Autowired
    public ArchivedRefundsExceptionsViewController(ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps, ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper, ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler) {
        this.archivedTransactionViewQueryOps = archivedTransactionViewQueryOps;
        this.archivedPaymentExceptionsViewMapper = archivedPaymentExceptionsViewMapper;
        this.falloutAndAlertingHandler = falloutAndAlertingHandler;
    }

    @Operation(summary = "retrieve refund details for a payment transaction id")
    @GetMapping("/refunds/{transactionId}")
    public List<RefundRequestResource> retrieveRefundsForOriginalTransactionId(@PathVariable String transactionId) throws SystemException{
        List<RefundRequestResource> refundRequestResources = null;
        List<ArchivedRefundLog> refundLogs = null;

        List<ArchivedRefundTransaction> refunds = archivedTransactionViewQueryOps.retrieveRefundsForTransaction(transactionId);
        if(!ObjectUtils.isEmpty(refunds) && !refunds.isEmpty()){
            refundLogs = archivedTransactionViewQueryOps.retrieveRefundLogsForTransaction(transactionId);
        }
        try{
            refundRequestResources = archivedPaymentExceptionsViewMapper.mapArchivedRefundPaymentExceptionViewListToRefundRequestResourceList(refunds);
            List<RequestLogResource> logResources = archivedPaymentExceptionsViewMapper.mapArchivedRefundLogToRequestLogResourceList(refundLogs);
            refundRequestResources.forEach(r -> r.setLogs(logResources));
        }catch (Exception ex) {
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedRefundPaymentExceptionsViewDTRMappingError(refunds, ex);
        }
        return refundRequestResources;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Refunds for a given userId", description = "")
    @GetMapping("/refunds/my-tasks")
    @ResponseBody
    public List<RefundTasksResource> fetchRefundTasksByUserId(@RequestHeader(value = "userId",required = true) String userId,
                                                              @RequestHeader(value = "statuses", required = true) List<PaymentExceptionStatus> statuses) throws SystemException
    {
        List<RefundTasksResource> refundMyTasksResourceList = null;
        List<RefundTasksResource> consolidateRefundTasksResources = null;
        List<ArchivedRefundTask> refundMyTasks = null;

        RefundTaskSearchParams searchParams = RefundTaskSearchParams.builder()
                .userId(userId).statuses(statuses)
                .build();

        refundMyTasks = archivedTransactionViewQueryOps.fetchArchivedRefundTasks(searchParams, RefundTaskSearchType.MY_TASKS);

        try{
            refundMyTasksResourceList =  archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(refundMyTasks);
            consolidateRefundTasksResources = archivedTransactionViewQueryOps.consolidateRefundTasks(refundMyTasksResourceList);
        }catch (Exception ex) {
            log.error("Error occurred while fetching Archived Refund Tasks with userID:{} and statuses:{}",userId, statuses, ex);
            throw falloutAndAlertingHandler.handleFetchArchivedRefundMyTasksError(refundMyTasks, ex);
        }
        return consolidateRefundTasksResources;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Refunds - Pending approvals by status", description = "")
    @GetMapping("/refunds/pending-approvals")
    @ResponseBody
    public List<RefundTasksResource> fetchRefundTasksByStatus(@RequestHeader(value = "statuses", required = true) List<PaymentExceptionStatus> statuses,
                                                              @RequestHeader(value = "reversalStatuses", required = false) List<PaymentExceptionStatus> reversalStatuses,
                                                              @RequestHeader(value = "spc-division-numbers", required = false) List<String> spcDivisionNumbers,
                                                              @RequestHeader(value = "invert", required = false) boolean invert) throws SystemException
    {
        List<RefundTasksResource> refundApprovalsResourceList = null;
        List<RefundTasksResource> consolidateRefundTasksResources = null;
        List<ArchivedRefundTask> refundTasks = null;

        RefundTaskSearchParams searchParams = RefundTaskSearchParams.builder()
                .statuses(statuses).reversalStatuses(reversalStatuses)
                .invert(invert).spcDivisionNumbers(spcDivisionNumbers)
                .build();

        refundTasks = archivedTransactionViewQueryOps.fetchArchivedRefundTasks(searchParams, RefundTaskSearchType.PENDING_APPROVAL);

        try{
            refundApprovalsResourceList =  archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(refundTasks);
            consolidateRefundTasksResources = archivedTransactionViewQueryOps.consolidateRefundTasks(refundApprovalsResourceList);
        }catch (Exception ex) {
            log.error("Error occurred while fetching Archived Refund Tasks with statuses:{}", statuses, ex);
            throw falloutAndAlertingHandler.handleFetchArchivedRefundPendingApprovalsError(refundTasks, ex);
        }
        return consolidateRefundTasksResources;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Refunds - Exceptions by status", description = "")
    @GetMapping("/refunds/exceptions")
    @ResponseBody
    public List<RefundTasksResource> fetchRefundTasksByExceptionStatus(@RequestHeader(value = "statuses", required = false) List<PaymentExceptionStatus> statuses,
                                                              @RequestHeader(value = "spc-division-numbers", required = false) List<String> spcDivisionNumbers,
                                                              @RequestHeader(value = "invert", required = false) boolean invert,
                                                              @RequestParam(value = "resolved", required = false) Boolean resolved,
                                                              @RequestParam(value = "handledExternally", required = false) Boolean handledExternally) throws SystemException
    {
        List<RefundTasksResource> refundExceptionsResourceList = null;
        List<RefundTasksResource> consolidateRefundTasksResources = null;
        List<ArchivedRefundTask> refundTasks = null;

        RefundTaskSearchParams searchParams = RefundTaskSearchParams.builder()
                .invert(invert).spcDivisionNumbers(spcDivisionNumbers)
                .handledExternally(handledExternally).resolved(resolved)
                .build();

        refundTasks = archivedTransactionViewQueryOps.fetchArchivedRefundTasks(searchParams, RefundTaskSearchType.EXCEPTIONS);

        try{
            refundExceptionsResourceList =  archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(refundTasks);
            consolidateRefundTasksResources = archivedTransactionViewQueryOps.consolidateRefundTasks(refundExceptionsResourceList);
        }catch (Exception ex) {
            log.error("Error occurred while fetching Archived Refund Tasks with statuses:{}", statuses, ex);
            throw falloutAndAlertingHandler.handleFetchArchivedRefundExceptionsError(refundTasks, ex);
        }
        return consolidateRefundTasksResources;
    }
}
