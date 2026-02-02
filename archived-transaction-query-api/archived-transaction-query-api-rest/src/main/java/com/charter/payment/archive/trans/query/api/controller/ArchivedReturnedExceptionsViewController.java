package com.charter.payment.archive.trans.query.api.controller;

import com.charter.error.handle.EndpointErrorHandling;
import com.charter.logging.aspect.EndpointLogging;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
import com.charter.payment.archive.persist.domain.views.ArchivedReturnedTransaction;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.RefundRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ReturnRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapper;
import com.charter.payment.common.exception.SystemException;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@EndpointLogging
@EndpointErrorHandling(exception = Exception.class)
@RequestMapping("archived-transaction-query/v2/payment-exceptions")
public class ArchivedReturnedExceptionsViewController {

    private final ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps;
    private final ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper;
    private final ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;

    @Autowired
    public ArchivedReturnedExceptionsViewController(ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps, ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper, ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler) {
        this.archivedTransactionViewQueryOps = archivedTransactionViewQueryOps;
        this.archivedPaymentExceptionsViewMapper = archivedPaymentExceptionsViewMapper;
        this.falloutAndAlertingHandler = falloutAndAlertingHandler;
    }

    @Operation(summary = "retrieve return details for a payment transaction id")
    @GetMapping("/returns/{transactionId}")
    public List<ReturnRecordResource> retrieveRefundsForOriginalTransactionId(@PathVariable String transactionId) throws SystemException {

        List<ArchivedReturnedTransaction> returns = archivedTransactionViewQueryOps.retrieveReturnsForTransaction(transactionId);
        try{
            return archivedPaymentExceptionsViewMapper.mapArchivedReturnPaymentExceptionviewListToReturnRecordResourceList(returns);
        }catch (Exception ex) {
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedReturnPaymentExceptionsViewDTRMappingError(returns, ex);
        }
    }
}
