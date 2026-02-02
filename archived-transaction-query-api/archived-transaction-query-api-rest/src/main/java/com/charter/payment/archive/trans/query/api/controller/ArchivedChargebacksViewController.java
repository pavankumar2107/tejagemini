package com.charter.payment.archive.trans.query.api.controller;

import com.charter.error.handle.EndpointErrorHandling;
import com.charter.logging.aspect.EndpointLogging;
import com.charter.payment.archive.persist.domain.views.ArchivedChargeback;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedPayment;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOps;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ChargebackRecordResource;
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
public class ArchivedChargebacksViewController {
    private final ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;
    private final ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps;
    private final ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper;

    public ArchivedChargebacksViewController(ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler,
                                                         ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps,
                                                         ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper){
        this.falloutAndAlertingHandler = falloutAndAlertingHandler;
        this.archivedTransactionViewQueryOps = archivedTransactionViewQueryOps;
        this.archivedPaymentExceptionsViewMapper = archivedPaymentExceptionsViewMapper;
    }

    @Operation(summary = "Retrieve Archived Payment Exceptions - Chargebacks for a given transaction Id", description = "")
    @GetMapping("/chargebacks/{transId}")
    @ResponseBody
    public List<ChargebackRecordResource> fetchArchivedChargebacks(@PathVariable String transId)
    {
        List<ArchivedChargeback> archivedChargebacks = null;
        List<ChargebackRecordResource> chargebackRecordResources = null;
        try{
            archivedChargebacks = archivedTransactionViewQueryOps.fetchArchivedChargebacks(transId);
            chargebackRecordResources = archivedPaymentExceptionsViewMapper.mapArchivedChargebackListToChargebackRecordResourceList(archivedChargebacks);
        }catch (Exception ex) {
            log.error("Error occurred while fetching archived chargeback transaction data", ex);
            throw falloutAndAlertingHandler.handleArchivedChargebacksDTRMappingError(archivedChargebacks, ex);
        }
        return chargebackRecordResources;
    }

}
