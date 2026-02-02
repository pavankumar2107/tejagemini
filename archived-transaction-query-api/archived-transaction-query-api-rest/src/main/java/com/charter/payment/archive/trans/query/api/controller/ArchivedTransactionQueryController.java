package com.charter.payment.archive.trans.query.api.controller;

import com.charter.error.handle.EndpointErrorHandling;
import com.charter.logging.aspect.EndpointLogging;
import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ChargebackRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.MisappliedPaymentRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.RefundRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ReturnRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsMapper;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionStatusResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.SearchResponseHeadersResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.mapper.ArchivedTransactionQueryAPIMapper;
import com.charter.payment.common.exception.SystemException;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.domain.trans.PaymentTransactionStatus;
import com.charter.payment.domain.trans.PaymentTransactionType;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.charter.payment.archive.persist.mapper.mapArchivedTransactionResultToEntityType.mapGeneralToOTP;
import static com.charter.payment.archive.persist.mapper.mapArchivedTransactionResultToEntityType.mapGeneralToRecurring;
import static com.charter.payment.archive.trans.query.api.config.ArchivePaymentTransactionUtils.sortArchivedFDPOTPRecurringTransactions;
import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@RestController
@EndpointLogging
@EndpointErrorHandling(exception = Exception.class)
@RequestMapping("archived-transaction-query/v1/transactions")
public class ArchivedTransactionQueryController {
    private final ArchivedTransactionQueryOps queryOps;

    private final ArchivedTransactionQueryAPIMapper archivedTransactionQueryAPIMapper;

    private final ArchivedPaymentExceptionsMapper archivedPaymentExceptionsMapper;

    private final ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;

    @Autowired
    public ArchivedTransactionQueryController(
            ArchivedTransactionQueryOps queryOps,
            ArchivedTransactionQueryAPIMapper archivedTransactionQueryAPIMapper,
            ArchivedPaymentExceptionsMapper archivedPaymentExceptionsMapper, ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler
    ) {
        this.queryOps = queryOps;
        this.archivedTransactionQueryAPIMapper = archivedTransactionQueryAPIMapper;
        this.archivedPaymentExceptionsMapper = archivedPaymentExceptionsMapper;
        this.falloutAndAlertingHandler = falloutAndAlertingHandler;
    }

    @Operation(summary = "Search Payment Transaction resources", description = "")
    @GetMapping("")
    @ResponseBody
    public ResponseEntity<List<PaymentTransactionResource>> searchPaymentTransactions(@RequestHeader(value = "client-id") String clientId,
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
        //TODO add log to mention v1 or v2
        List<PaymentTransactionStatus> statuses = this.archivedTransactionQueryAPIMapper.mapPaymentTransactionStatusResourceToDomain(statusList);

        if(!Optional.ofNullable(sortFields).map(List::size).orElse(0).equals(Optional.ofNullable(sortDirections).map(List::size).orElse(0))) {
            throw new ValidationException("Each sort field must have specified sort direction");
        }

        Map<String, SortDirection> sort = null;
        if(!ObjectUtils.isEmpty(sortFields) && !ObjectUtils.isEmpty(sortDirections)) {
            sort = IntStream.range(0,sortFields.size()).boxed()
                    .collect(Collectors.toMap(sortFields::get, sortDirections::get));
        }

        List<PaymentTransactionResource> resultResources = null;

        // used for response header
        SearchResult<?> searchResult;

        if( transactionType == ArchivedTransactionType.FDP_OTP ) {
            ArchivedPaymentTransactionSearch<ArchivedFDPOTPTransaction> searchFDPOPTParameters = ArchivedPaymentTransactionSearch.<ArchivedFDPOTPTransaction>builder()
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
                    .channel(channel)
                    .firstSix(firstSix)
                    .lastFour(lastFour)
                    .archivedTransactionType(transactionType)
                    .spsTransId(spsTransId)
                    .invertStatus(invertStatus)
                    .sort(sort)
                    .invertSpcDivision(invertSpcDivision)
                    .build();

            SearchResult<ArchivedFDPOTPTransaction> searchFDPOTPResult = queryOps.searchArchivedFDPOTPPaymentTransactions(searchFDPOPTParameters);
            searchResult = searchFDPOTPResult;

            try {
                resultResources = archivedTransactionQueryAPIMapper.minifyPaymentTransactionResource( archivedTransactionQueryAPIMapper.mapArchivedFDPOTPTransactionListToPaymentTransactionResourceList(searchFDPOTPResult.getResults()) );
            } catch (UnsupportedOperationException e) {
                log.error("An unexpected mapping error occurred: {}", e.getMessage());
                throw new ValidationException(e.getMessage());
            } catch (Exception ex) {
                log.error("Mapping exception", ex);
                throw falloutAndAlertingHandler.handleArchivedFDPOPTTransactionsDTRMappingError(searchFDPOTPResult.getResults(), ex);
            }
        }else if ( transactionType == ArchivedTransactionType.RECURRING ) {
            ArchivedPaymentTransactionSearch<ArchivedRecurringTransaction> searchRecurringParameters = ArchivedPaymentTransactionSearch.<ArchivedRecurringTransaction>builder()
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
                    .pmTypes(pmTypes)
                    .pmTypesIncludeEmpty(pmTypesInlcudeEmpty)
                    .onlyDeposits(onlyDeposits)
                    .providerRefTransId(providerRefTransId)
                    .refundTransId(refundTransId)
                    .authTransactionId(authTransactionId)
                    .channel(channel)
                    .firstSix(firstSix)
                    .lastFour(lastFour)
                    .archivedTransactionType(transactionType)
                    .spsTransId(spsTransId)
                    .statusList(statuses)
                    .invertStatus(invertStatus)
                    .sort(sort)
                    .invertSpcDivision(invertSpcDivision)
                    .build();

            SearchResult<ArchivedRecurringTransaction> searchRecurringResult = queryOps.searchArchivedRecurringPaymentTransactions(searchRecurringParameters);
            searchResult = searchRecurringResult;

            try{
                resultResources = archivedTransactionQueryAPIMapper.minifyPaymentTransactionResource( archivedTransactionQueryAPIMapper.mapArchivedRecurringTransactionListToPaymentTransactionResourceList(searchRecurringResult.getResults()) );
            }catch (UnsupportedOperationException e) {
                log.error("An unexpected mapping error occurred: {}", e.getMessage());
                throw new ValidationException(e.getMessage());
            } catch (Exception ex) {
                log.error("Mapping exception", ex);
                throw falloutAndAlertingHandler.handleArchivedRecurringTransactionsDTRMappingError(searchRecurringResult.getResults(), ex);
            }
        }else if (transactionType == ArchivedTransactionType.ALL) {
            ArchivedPaymentTransactionSearch<ArchivedFDPOTPRecurringTransaction> searchFDPOTPRecurringParameters = ArchivedPaymentTransactionSearch.<ArchivedFDPOTPRecurringTransaction>builder()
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
                    .pmTypes(pmTypes)
                    .pmTypesIncludeEmpty(pmTypesInlcudeEmpty)
                    .onlyDeposits(onlyDeposits)
                    .providerRefTransId(providerRefTransId)
                    .refundTransId(refundTransId)
                    .authTransactionId(authTransactionId)
                    .channel(channel)
                    .firstSix(firstSix)
                    .lastFour(lastFour)
                    .archivedTransactionType(transactionType)
                    .spsTransId(spsTransId)
                    .statusList(statuses)
                    .invertStatus(invertStatus)
                    .sort(sort)
                    .invertSpcDivision(invertSpcDivision)
                    .build();

            SearchResult<ArchivedFDPOTPRecurringTransaction> searchFDPOTPRecurringResult = queryOps.searchArchivedFDPOTPRecurringPaymentTransactions(searchFDPOTPRecurringParameters);
            List<ArchivedRecurringTransaction> recurringTransactions = mapGeneralToRecurring(searchFDPOTPRecurringResult.getResults());
            List<ArchivedFDPOTPTransaction> otpTransactions = mapGeneralToOTP(searchFDPOTPRecurringResult.getResults());

            searchResult = searchFDPOTPRecurringResult;

            try{
                List<PaymentTransactionResource> otpPTR = archivedTransactionQueryAPIMapper.mapArchivedRecurringTransactionListToPaymentTransactionResourceList(recurringTransactions);
                List<PaymentTransactionResource> recurringPTR = archivedTransactionQueryAPIMapper.mapArchivedFDPOTPTransactionListToPaymentTransactionResourceList(otpTransactions);

                List<PaymentTransactionResource> combined = Stream.concat(otpPTR.stream(), recurringPTR.stream()).toList();
                resultResources = archivedTransactionQueryAPIMapper.minifyPaymentTransactionResource( combined );

                List<ArchivedFDPOTPRecurringTransaction> resultsForSort = searchFDPOTPRecurringResult.getResults();
                sortArchivedFDPOTPRecurringTransactions(resultResources, resultsForSort);
            }catch (UnsupportedOperationException e) {
                log.error("An unexpected mapping error occurred: {}", e.getMessage());
                throw new ValidationException(e.getMessage());
            } catch (Exception ex) {
                log.error("Mapping exception", ex);
                throw falloutAndAlertingHandler.handleArchivedPaymentTransactionsDTRMappingError(searchFDPOTPRecurringResult.getResults(), ex);
            }
        }else{
            throw new ValidationException("Unsupported transaction type");
        }

        fetchPaymentExceptionInformation(resultResources);

        return ResponseEntity.ok().headers(new SearchResponseHeadersResource(searchResult)).body(resultResources);
    }

    @Operation(summary = "Search for archived transactions made with a payment method")
    @GetMapping(value = "/related-payments")
    @ResponseBody
    public ResponseEntity<List<PaymentTransactionResource>> getRelatedPayments(@RequestHeader(value = "page-number", required = false, defaultValue = "1") int pageNumber,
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
        SearchResult<ArchivedFDPOTPTransaction> searchFDPOTPResults = queryOps.searchFDPOTPRelatedPayments(pageNumber, pageSize, spmId, token, routingNumber, accountNumber, Boolean.valueOf(failedPending));
        SearchResult<ArchivedRecurringTransaction> searchRecurringResults = queryOps.searchRecurringRelatedPayments(pageNumber, pageSize, spmId, token, routingNumber, accountNumber, Boolean.valueOf(failedPending));
        List<PaymentTransactionResource> transactions = null;
        try {
            transactions = archivedTransactionQueryAPIMapper.minifyPaymentTransactionResource(archivedTransactionQueryAPIMapper.mapArchivedFDPOTPTransactionListToPaymentTransactionResourceList(searchFDPOTPResults.getResults()));
            }catch (UnsupportedOperationException e) {
            log.error("An unexpected mapping error occurred: {}", e.getMessage());
            throw new ValidationException(e.getMessage());
        } catch (Exception ex) {
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedFDPOPTTransactionsDTRMappingError(searchFDPOTPResults.getResults(), ex);
        }
        try {
            transactions.addAll(archivedTransactionQueryAPIMapper.minifyPaymentTransactionResource(archivedTransactionQueryAPIMapper.mapArchivedRecurringTransactionListToPaymentTransactionResourceList(searchRecurringResults.getResults())));
        }catch (UnsupportedOperationException e) {
            log.error("An unexpected mapping error occurred: {}", e.getMessage());
            throw new ValidationException(e.getMessage());
        } catch (Exception ex) {
            log.error("Mapping exception", ex);
            throw falloutAndAlertingHandler.handleArchivedRecurringTransactionsDTRMappingError(searchRecurringResults.getResults(), ex);
        }

        //Below steps are used to take care of the nullpointer exception while comparing processed timestamp
        //We are manually adding 'Instant.ofEpochSecond(0)' to populate the processed timestamp
        //for transactions which have processing timestamp as null
        List<PaymentTransactionResource> nullProcessedTimestampTransIds = transactions.stream()
                .filter(t -> (t.getProcessedTimestamp() == null))
                .collect(Collectors.toList());

        transactions.removeAll(nullProcessedTimestampTransIds);
        nullProcessedTimestampTransIds.stream().forEach(t->t.setProcessedTimestamp(Instant.ofEpochSecond(0)));
        transactions.addAll(nullProcessedTimestampTransIds);

        //Sorting the transactions by processed timestamp in reverse order to display the top 500 related payments.
        transactions = transactions.stream().sorted(Comparator.comparing(PaymentTransactionResource::getProcessedTimestamp))
                .sorted(Collections.reverseOrder()).limit(500).collect(Collectors.toList());

        fetchPaymentExceptionInformation(transactions);

        return ResponseEntity.ok().headers(new SearchResponseHeadersResource(
                searchFDPOTPResults,
                searchFDPOTPResults.getSearchDuration() + searchRecurringResults.getSearchDuration(),
                transactions.size()
        )).body(transactions);
    }

    private void fetchPaymentExceptionInformation(List<PaymentTransactionResource> resultResources){
        try{
            //Fetching the payment exceptions information
            List<String> resultTransactionIds = resultResources.stream().map(r-> r.getTransactionId()).collect(Collectors.toList());

            //Fetching and mapping Refund payment exceptions
            List<ArchivedRefundPaymentException> resultRefundsList = queryOps.retrieveRefundsForResultTransactions(resultTransactionIds);
            List<RefundRequestResource> refundResources = archivedPaymentExceptionsMapper.mapArchivedRefundPaymentExceptionListToRefundRequestResourceList(resultRefundsList);
            log.info("Successfully retrieved refund payment exceptions information");

            //Fetching and mapping Return payment exceptions
            List<ArchivedReturnPaymentException> resultReturnsList = queryOps.retrieveReturnsForResultTransactions(resultTransactionIds);
            List<ReturnRecordResource> returnResources = archivedPaymentExceptionsMapper.mapArchivedReturnPaymentExceptionListToReturnRecordResourceList(resultReturnsList);
            log.info("Successfully retrieved return payment exceptions information");

            //Fetching and mapping Chargeback payment exceptions
            List<ArchivedChargebackPaymentException> resultChargebacksList = queryOps.retrieveChargebacksForResultTransactions(resultTransactionIds);
            List<ChargebackRecordResource> chargebackResources = archivedPaymentExceptionsMapper.mapArchivedChargebackPaymentExceptionListToChargebackRecordResourceList(resultChargebacksList);
            log.info("Successfully retrieved chargeback payment exceptions information");

            //Fetching and mapping Misapplied payment exceptions
            List<ArchivedMisappliedPaymentException> resultMisappliedPaymentsList = queryOps.retrieveMisappliedPaymentsForResultTransactions(resultTransactionIds);
            List<MisappliedPaymentRequestResource> misappliedResources = archivedPaymentExceptionsMapper.mapArchivedMisappliedPaymentExceptionsToMisappliedPaymentRequestResources(resultMisappliedPaymentsList);
            log.info("Successfully retrieved misapplied payment exceptions information");

            for (PaymentTransactionResource pt : resultResources) {
                pt.setRefunds(refundResources.stream().filter(ref -> ref.getOriginalDepositTransactionId().equalsIgnoreCase(pt.getTransactionId())).collect(Collectors.toList()));
                pt.setChargebacks(chargebackResources.stream().filter(cb -> cb.getDepositTransactionId().equalsIgnoreCase(pt.getTransactionId())).collect(Collectors.toList()));
                pt.setMisappliedPayments(misappliedResources.stream().filter(mp -> mp.getOriginalDepositTransactionId().equalsIgnoreCase(pt.getTransactionId())).collect(Collectors.toList()));
                Optional<ReturnRecordResource> returnRecordResourceOptional = returnResources.stream().filter(ret -> ret.getOriginalDepositTransactionId().equalsIgnoreCase(pt.getTransactionId())).findFirst();
                pt.setReturnResource(returnRecordResourceOptional.isPresent() ? returnRecordResourceOptional.get() : null);
            }
        }catch(Exception e)
        {
            log.error("Error occurred while fetching payment exception information:" , e);
        }
    }
}
