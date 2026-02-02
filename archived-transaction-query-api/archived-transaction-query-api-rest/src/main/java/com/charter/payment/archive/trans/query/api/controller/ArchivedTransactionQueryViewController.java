package com.charter.payment.archive.trans.query.api.controller;

import com.charter.error.handle.EndpointErrorHandling;
import com.charter.logging.aspect.EndpointLogging;
import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.*;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ChargebackRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.MisappliedPaymentRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.RefundRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ReturnRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapper;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionsListViewResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionStatusResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.mapper.ArchivedTransactionQueryAPIMapper;
import com.charter.payment.archive.trans.query.api.resources.transactions.mapper.ArchivedTransactionViewQueryAPIMapper;
import com.charter.payment.common.exception.NotFoundException;
import com.charter.payment.common.exception.SystemException;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.domain.trans.PaymentTransactionStatus;
import com.charter.payment.domain.trans.PaymentTransactionType;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@RestController
@EndpointLogging
@EndpointErrorHandling(exception = Exception.class)
@RequestMapping("archived-transaction-query/v2/transactions")
public class ArchivedTransactionQueryViewController {
    private final ArchivedTransactionQueryAPIMapper archivedTransactionQueryAPIMapper;
    private final ArchivedTransactionViewQueryAPIMapper  archivedTransactionViewQueryAPIMapper;
    private final ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps;
    private final ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper;
    private final ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;



    public ArchivedTransactionQueryViewController(ArchivedTransactionQueryAPIMapper archivedTransactionQueryAPIMapper, ArchivedTransactionViewQueryAPIMapper archivedTransactionViewQueryAPIMapper, ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps, ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper, ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler) {
        this.archivedTransactionQueryAPIMapper = archivedTransactionQueryAPIMapper;
        this.archivedTransactionViewQueryAPIMapper = archivedTransactionViewQueryAPIMapper;
        this.archivedTransactionViewQueryOps = archivedTransactionViewQueryOps;
        this.archivedPaymentExceptionsViewMapper = archivedPaymentExceptionsViewMapper;
        this.falloutAndAlertingHandler = falloutAndAlertingHandler;
    }

    @Operation(summary = "Search Payment Transaction resources", description = "")
    @GetMapping("")
    @ResponseBody
    public ResponseEntity<List<PaymentTransactionsListViewResource>> searchPaymentTransactions(@RequestHeader(value = "client-id") String clientId,
                                                                                               @RequestHeader(value = "user-id", required = false) String userID,
                                                                                               @RequestHeader(value = "transaction-id") String transactionId,
                                                                                               @RequestHeader(value = "page-number", required = false) Integer pageNumber,
                                                                                               @RequestHeader(value = "page-size", required = false) Integer pageSize,
                                                                                               @RequestHeader(value = "billing-account-number", required = false) String ban,
                                                                                               @RequestHeader(value = "spc-division-numbers", required = false) List<String> spcDivNumbers,
                                                                                               @RequestHeader(value = "solo-account-id", required = false) Long soloAccountNo,
                                                                                               @RequestHeader(value = "spm-id", required = false) String spmId,
                                                                                               @RequestHeader(value = "min-amount", required = false) BigDecimal minAmount,
                                                                                               @RequestHeader(value = "max-amount", required = false) BigDecimal maxAmount,
                                                                                               @RequestHeader(value = "amount", required = false) BigDecimal amount,
                                                                                               @RequestHeader(value = "min-date", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate minDate,
                                                                                               @RequestHeader(value = "max-date", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate maxDate,
                                                                                               @RequestHeader(value = "min-date-time", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime minDateTime,
                                                                                               @RequestHeader(value = "max-date-time", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime maxDateTime,
                                                                                               @RequestHeader(value = "type", required = false) PaymentTransactionType type,
                                                                                               @RequestHeader(value = "status", required = false) List<PaymentTransactionStatusResource> statusList,
                                                                                               @RequestHeader(value = "payment-method-type", required = false) List<PaymentMethodType> pmTypes,
                                                                                               @RequestHeader(value = "payment-method-type-include-empty", required = false) boolean pmTypesInlcudeEmpty,
                                                                                               @RequestHeader(value = "only-deposits", required = false) boolean onlyDeposits,
                                                                                               @RequestHeader(value = "provider-ref-trans-id", required = false) String providerRefTransId,
                                                                                               @RequestHeader(value = "refund-trans-id", required = false) String refundTransId,
                                                                                               @RequestHeader(value = "auth-transaction-id", required = false) String authTransactionId,
                                                                                               @RequestHeader(value = "channel", required = false) String channel,
                                                                                               @RequestHeader(value = "first-six", required = false) String firstSix,
                                                                                               @RequestHeader(value = "last-four", required = false) String lastFour,
                                                                                               @RequestHeader(value = "transaction-type", required = false) ArchivedTransactionType transactionType,
                                                                                               @RequestHeader(value = "sps-trans-id", required = false) String spsTransId,
                                                                                               @RequestHeader(value = "invert-status", required = false) Boolean invertStatus,
                                                                                               @RequestHeader(value = "sort-fields", required = false) List<String> sortFields,
                                                                                               @RequestHeader(value = "sort-directions", required = false) List<SortDirection> sortDirections,
                                                                                               @RequestHeader(value = "invert-spc-division",required = false) boolean invertSpcDivision) throws SystemException
    {
        List<PaymentTransactionStatus> statuses = this.archivedTransactionQueryAPIMapper.mapPaymentTransactionStatusResourceToDomain(statusList);

        if(!Optional.ofNullable(sortFields).map(List::size).orElse(0).equals(Optional.ofNullable(sortDirections).map(List::size).orElse(0))) {
            throw new ValidationException("Each sort field must have specified sort direction");
        }
        ArchivedPaymentTransactionSearch<ArchivedTransaction> searchParameters = ArchivedPaymentTransactionSearch.<ArchivedTransaction>builder()
                .pageNumber(pageNumber)
                .pageSize(pageSize)
                .billingAccountNumber(ban)
                .spcDivisionIds(spcDivNumbers)
                .soloAccountNumber(soloAccountNo)
                .spmId(spmId)
                .minAmount(minAmount)
                .maxAmount(maxAmount)
                .amount(amount)
                .minDateTime(minDate != null ? minDate.atStartOfDay() : minDateTime)
                .maxDateTime(maxDate != null ? maxDate.atTime(LocalTime.MAX) : maxDateTime)
                .transactionType(type)
                .statusList(statuses)
                .pmTypes(pmTypes)
                .pmTypesIncludeEmpty(pmTypesInlcudeEmpty)
                .onlyDeposits(onlyDeposits)
                .providerRefTransId(providerRefTransId)
                .refundTransId(refundTransId)
                .authTransactionId(authTransactionId)
                .firstSix(firstSix)
                .lastFour(lastFour)
                .archivedTransactionType(transactionType)
                .spsTransId(spsTransId)
                .invertStatus(invertStatus)
                .sort(null)
                .invertSpcDivision(invertSpcDivision)
                .build();
        List<ArchivedTransaction> archivedPaymentTransactionList = archivedTransactionViewQueryOps.searchArchivedPaymentTransactions(searchParameters);
        try{
            return new ResponseEntity<>(archivedTransactionViewQueryAPIMapper.mapArchivedTransactionListToPaymentTransactionViewListResource(archivedPaymentTransactionList), HttpStatus.OK);

        }catch (Exception ex){
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedPaymentListViewDTRMappingError(archivedPaymentTransactionList, ex);
        }

    }

    @Operation(summary = "Search Payment Transaction by transaction id", description = "")
    @GetMapping("/{transactionId}")
    @ResponseBody
    public ResponseEntity<PaymentTransactionResource> searchPaymentTransaction(@PathVariable String transactionId,
                                                                               @RequestHeader(value = "spc-division-numbers", required = false) List<String> spcDivId,
                                                                               @RequestHeader(value = "invert-spc-division",required = false) boolean invertSpcDivision,
                                                                               @RequestHeader(value = "invert-status", required = false, defaultValue = "false") Boolean invertStatus,
                                                                               @RequestHeader(value = "status", required = false , defaultValue = "COMPLETE") List<PaymentTransactionStatusResource> statusList) {
        List<PaymentTransactionStatus> statuses = this.archivedTransactionQueryAPIMapper.mapPaymentTransactionStatusResourceToDomain(statusList);
        ArchivedPaymentTransactionSearch<ArchivedTransaction> searchParameters = ArchivedPaymentTransactionSearch.<ArchivedTransaction>builder()
                .spcDivisionIds(spcDivId)
                .statusList(statuses)
                .pmTypesIncludeEmpty(true)
                .spsTransId(transactionId)
                .invertStatus(invertStatus)
                .invertSpcDivision(invertSpcDivision)
                .build();
        List<ArchivedTransaction> archivedTransactionList = archivedTransactionViewQueryOps.searchArchivedPaymentTransactions(searchParameters);
        List<PaymentTransactionResource> paymentTransactionResourceList = null;
        try {
            paymentTransactionResourceList = archivedTransactionViewQueryAPIMapper.minifyPaymentTransactionResource(archivedTransactionViewQueryAPIMapper.mapArchivedTransactionListToPaymentTransactionResourceList(archivedTransactionList));
        } catch (Exception ex) {
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedPaymentViewDTRMappingError(paymentTransactionResourceList, ex);
        }

        // fetch the exception details based on the exceptions present in the transaction
        if(paymentTransactionResourceList.isEmpty()){
            throw new NotFoundException("Transaction" , transactionId);
        }
        fetchPaymentExceptionInformation (paymentTransactionResourceList.get(0));
        return new ResponseEntity<>(paymentTransactionResourceList.get(0), HttpStatus.OK);

    }

    @Operation(summary = "Search for archived transactions made with a payment method")
    @GetMapping(value = "/related-payments")
    @ResponseBody
    public ResponseEntity<List<PaymentTransactionsListViewResource>> getRelatedPayments(@RequestHeader(value = "page-number", required = false, defaultValue = "1") int pageNumber,
                                                                                        @RequestHeader(value = "page-size", required = false, defaultValue = "10") int pageSize,
                                                                                        @RequestHeader(value = "spm-id", required = false) String spmId,
                                                                                        @RequestHeader(value = "card-token", required = false) String token,
                                                                                        @RequestHeader(value = "routing-number", required = false) String routingNumber,
                                                                                        @RequestHeader(value = "account-number", required = false) String accountNumber,
                                                                                        @RequestHeader(value = "failed-pending", required = false) Boolean failedPending) {
        if (isEmpty(spmId) && isEmpty(token) && isEmpty(routingNumber) && isEmpty(accountNumber)) {
            throw new ValidationException("Error searching for archived transactions by method of payment, requires an spmId, a credit card token, an account number, and/or a routing number");
        }
        if (isEmpty(routingNumber) ^ isEmpty(accountNumber)) {
            throw new ValidationException("When searching by EFT accountNumber and routingNumber, both are required");
        }
        if (!isEmpty(routingNumber) && !isEmpty(token)) {
            throw new ValidationException("Cannot search by both token and routing/account numbers");
        }
        List<PaymentTransactionStatus> statuses = List.of(PaymentTransactionStatus.valueOf(PaymentTransactionStatus.COMPLETE.getTypeValue()));

        ArchivedPaymentTransactionSearch<ArchivedTransaction> searchParameters = ArchivedPaymentTransactionSearch.<ArchivedTransaction>builder()
                .accountNumber(accountNumber)
                .routingNumber(routingNumber)
                .token(token)
                .statusList(statuses)
                .invertStatus(failedPending? true : false)
                .build();
        List<ArchivedTransaction> archivedPaymentTransactionList = archivedTransactionViewQueryOps.searchArchivedPaymentTransactions(searchParameters);
        try{
            return new ResponseEntity<>(archivedTransactionViewQueryAPIMapper.mapArchivedTransactionListToPaymentTransactionViewListResource(archivedPaymentTransactionList), HttpStatus.OK);

        }catch (Exception ex){
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedPaymentListViewDTRMappingError(archivedPaymentTransactionList, ex);
        }
    }


    private void fetchPaymentExceptionInformation(PaymentTransactionResource transaction){
        String transId = transaction.getTransactionId();

        try{
            if(transaction.getRefundsPresent()){
                List<ArchivedRefundTransaction> resultRefundsList = archivedTransactionViewQueryOps.retrieveRefundsForTransaction(transId);
                List<RefundRequestResource> refundRequestResources = archivedPaymentExceptionsViewMapper.mapArchivedRefundPaymentExceptionViewListToRefundRequestResourceList(resultRefundsList);
                transaction.setRefunds(refundRequestResources);
            }
            if(transaction.getChargebacksPresent()){
                List<ArchivedChargeback>  archivedChargebacks = archivedTransactionViewQueryOps.fetchArchivedChargebacks(transId);
                List<ChargebackRecordResource>  chargebackRecordResources = archivedPaymentExceptionsViewMapper.mapArchivedChargebackListToChargebackRecordResourceList(archivedChargebacks);
                transaction.setChargebacks(chargebackRecordResources);
            }
            if(transaction.getReturnPresent()){
                List<ArchivedReturnedTransaction> resultReturnsList = archivedTransactionViewQueryOps.retrieveReturnsForTransaction(transId);
                List<ReturnRecordResource> returnRecordResources = archivedPaymentExceptionsViewMapper.mapArchivedReturnPaymentExceptionviewListToReturnRecordResourceList(resultReturnsList);
                transaction.setReturnResource(returnRecordResources != null && !returnRecordResources.isEmpty() ? returnRecordResources.get(0) : null);
            }
            if(transaction.getMisappliedPresent()){
                List<ArchivedMisappliedPayment> misappliedPaymentExceptions = archivedTransactionViewQueryOps.fetchArchivedMisappliedPaymentExceptions(transId);
                List<MisappliedPaymentRequestResource> misappliedPaymentRequestResources = archivedPaymentExceptionsViewMapper.mapArchivedMisappliedPaymentsToMisappliedPaymentRequestResources(misappliedPaymentExceptions);
                transaction.setMisappliedPayments(misappliedPaymentRequestResources);
            }
        }
        catch (Exception e){
            log.error("Error while fetching payment exception information", e);
        }
        finally {
            log.info("Successfully retrieved payment exception information");
        }
    }

}
