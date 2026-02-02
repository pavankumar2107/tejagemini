package com.charter.payment.archive.trans.query.api.controller;

import com.charter.error.handle.EndpointErrorHandling;
import com.charter.logging.aspect.EndpointLogging;
import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;
import com.charter.payment.archive.persist.resource.MisappliedPaymentTasksResource;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.*;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsMapper;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@EndpointLogging
@EndpointErrorHandling(exception = Exception.class)
@RequestMapping("archived-transaction-query/v1/payment-exceptions")
public class ArchivedPaymentExceptionsController {

    private final ArchivedTransactionQueryOps archivedTransactionQueryOps;

    private final ArchivedPaymentExceptionsMapper archivedPaymentExceptionsMapper;

    private final ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;

    public ArchivedPaymentExceptionsController(ArchivedTransactionQueryOps archivedTransactionQueryOps, ArchivedPaymentExceptionsMapper archivedPaymentExceptionsMapper, ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler) {
        this.archivedTransactionQueryOps = archivedTransactionQueryOps;
        this.archivedPaymentExceptionsMapper = archivedPaymentExceptionsMapper;
        this.falloutAndAlertingHandler = falloutAndAlertingHandler;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Chargebacks for a given transaction Id", description = "")
    @GetMapping("/chargebacks/{transId}")
    @ResponseBody
    public List<ChargebackRecordResource> fetchArchivedChargebackTransactions(@PathVariable String transId)
    {
        List<ChargebackRecordResource> chargebacksResources = null;
        List<ArchivedChargebackPaymentException> chargebacks = null;
        try{
            chargebacks = archivedTransactionQueryOps.fetchArchivedChargebacks(transId);
            chargebacksResources = archivedPaymentExceptionsMapper.mapArchivedChargebackPaymentExceptionListToChargebackRecordResourceList(chargebacks);
        }catch (Exception ex) {
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedChargebackPaymentExceptionsDTRMappingError(chargebacks, ex);
        }
        return chargebacksResources;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Refunds for a given transaction Id", description = "")
    @GetMapping("/refunds/{transId}")
    @ResponseBody
    public List<RefundRequestResource> fetchArchivedRefundTransactions(@PathVariable String transId)
    {
        List<ArchivedRefundPaymentException> refunds = null;
        List<RefundRequestResource> refundRequestResources = null;

        try{
           refunds = archivedTransactionQueryOps.fetchArchivedRefunds(transId);
           refundRequestResources = archivedPaymentExceptionsMapper.mapArchivedRefundPaymentExceptionListToRefundRequestResourceList(refunds);
        }catch (Exception ex) {
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedRefundPaymentExceptionsDTRMappingError(refunds, ex);
        }
        return refundRequestResources;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Returns for a given transaction Id", description = "")
    @GetMapping("/returns/{transId}")
    @ResponseBody
    public ReturnRecordResource fetchArchivedReturnTransactions(@PathVariable String transId)
    {
        ArchivedReturnPaymentException returnPaymentException = null;
        ReturnRecordResource returnRecordResource = null;
        try{
            returnPaymentException = archivedTransactionQueryOps.fetchArchivedReturn(transId);
            returnRecordResource = archivedPaymentExceptionsMapper.mapArchivedReturnPaymentExceptionToReturnRecordResource(returnPaymentException);
        }catch (Exception ex) {
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedReturnedPaymentExceptionDTRMappingError(returnPaymentException, ex);
        }
        return returnRecordResource;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Misapplied payments for a given transaction Id", description = "")
    @GetMapping("/misapplied-payments/{transId}")
    @ResponseBody
    public List<MisappliedPaymentRequestResource> fetchMisappliedPaymentTransactions(@PathVariable String transId)
    {
        List<ArchivedMisappliedPaymentException> misappliedPaymentExceptions = null;
        List<MisappliedPaymentRequestResource> misappliedPaymentRequestResources = null;
        try{
            misappliedPaymentExceptions = archivedTransactionQueryOps.fetchArchivedMisappliedPaymentExceptions(transId);
            misappliedPaymentRequestResources = archivedPaymentExceptionsMapper.mapArchivedMisappliedPaymentExceptionsToMisappliedPaymentRequestResources(misappliedPaymentExceptions);
        }catch (Exception ex) {
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedMisappliedPaymentExceptionDTRMappingError(misappliedPaymentExceptions, ex);
        }
        return misappliedPaymentRequestResources;
    }
}
