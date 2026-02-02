package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery;

import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import com.charter.payment.archive.persist.resource.MisappliedPaymentTasksResource;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.bl.common.rest.PaymentRestClientHelper;
import com.charter.payment.bl.common.rest.PaymentRestErrorHelper;


import com.charter.payment.bl.common.rest.annotation.HttpMethod;
import com.charter.payment.bl.common.rest.annotation.RestClient;
import com.charter.payment.bl.common.rest.annotation.RestClientOperation;
import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.common.Service;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.logging.StringToResource;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesRestErrorHelper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.mapper.CreditServicesArchivedTransactionQueryMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.mapper.CreditServicesArchivedTransactionViewQueryMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.PaymentTransactionListViewResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.PaymentTransactionResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.mapper.CreditsQueryServicesMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.ChargebackRecordResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.MisappliedPaymentRequestResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.RefundRequestResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.ReturnRecordResource;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@RestClient(thisService = Service.CREDIT_SERVICES_UI, clientOf = Service.TRANSACTION_QUERY)
@Component( value = "CreditServicesBLArchivedTransactionQueryServicesRestClient" )
public class ArchivedTransactionQueryServicesRestClient implements ArchivedTransactionQueryServices {
    private final String archivedTransactionQueryApiUrl;
    private final String archivedTransactionQueryApiViewUrl;
    private final WebClient webClient;
    private final WebClient viewWebClient;
    private final String resourceName = "archived-transaction-query-api";
    private final CreditServicesArchivedTransactionQueryMapper transactionQueryMapper;
    private final CreditsQueryServicesMapper paymentExceptionsMapper;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-M-d");
    private final ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServices;
    private final CreditServicesAuthenticationHandler authHandler;
    private final CreditServicesArchivedTransactionViewQueryMapper creditServicesArchivedTransactionViewQueryMapper;
    @Autowired
    public ArchivedTransactionQueryServicesRestClient(WebClient.Builder builder,
                                                      CreditServicesUIBackendProperties properties,
                                                      CreditServicesArchivedTransactionQueryMapper transactionQueryMapper,
                                                      CreditsQueryServicesMapper paymentExceptionsMapper,
                                                      ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServices,
                                                      CreditServicesAuthenticationHandler authHandler, CreditServicesArchivedTransactionViewQueryMapper creditServicesArchivedTransactionViewQueryMapper)
    {
        this.archivedTransactionQueryApiUrl = properties.getArchivedTransQueryApiUrl();
        this.archivedTransactionQueryApiViewUrl = properties.getArchivedTransQueryApiViewUrl();
        this.webClient = builder.baseUrl(this.archivedTransactionQueryApiUrl).build();
        this.viewWebClient = builder.baseUrl(this.archivedTransactionQueryApiViewUrl).build();
        this.transactionQueryMapper = transactionQueryMapper;
        this.paymentExceptionsMapper = paymentExceptionsMapper;
        this.serviceConfigPropertyHelperServices = serviceConfigPropertyHelperServices;
        this.authHandler = authHandler;
        this.creditServicesArchivedTransactionViewQueryMapper = creditServicesArchivedTransactionViewQueryMapper;
    }

    @Override
    public APIResponseContainerModel<List<ArchivedTransactionModel>> retrieveTransactions(TransactionSearchParamsModel searchParams, int page, int pageSize) {
        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        headers.add("page-number", String.valueOf(page));
        headers.add("page-size", String.valueOf(pageSize));
        headers.add("only-deposits", String.valueOf(true));

        addIfPresent(headers, "min-date",
                     Optional.ofNullable(searchParams.getDateRangeFrom()).map(ld -> ld.format(dtf)).orElse(null)
        );
        addIfPresent(headers, "max-date",
                     Optional.ofNullable(searchParams.getDateRangeTo()).map(ld -> ld.format(dtf)).orElse(null)
        );

        addIfPresent(headers, "billing-account-number", searchParams.getBillingAccountNumber());
        addIfPresent(headers, "provider-ref-trans-id", searchParams.getProviderRefTransid());
        addIfPresent(headers, "refund-trans-id", searchParams.getRefundTransId());
        addIfPresent(headers, "first-six", searchParams.getCCFirst6());
        addIfPresent(headers, "last-four", searchParams.getLast4());
        addIfPresent(headers, "transaction-type", searchParams.getTransactionType());
        addIfPresent(headers, "sps-trans-id", searchParams.getSpsTransId());
        if(!ObjectUtils.isEmpty(searchParams.getSortBy())){
            addIfPresent(headers, "sort-fields", String.join(",", searchParams.getSortBy()));
        }
        if(!ObjectUtils.isEmpty(searchParams.getSortDirection())){
            addIfPresent(headers, "sort-directions", !searchParams.getSortDirection().isEmpty()?String.join(",", searchParams.getSortDirection()):null);
        }

        if(!ObjectUtils.isEmpty(searchParams.getSpectrumCoreDivisionId())){
            addIfPresent(headers, "spc-division-numbers", searchParams.getSpectrumCoreDivisionId());
            addIfPresent(headers, "invert-spc-division", false);
        }
        else{
            addIfPresent(headers, "spc-division-numbers", String.join(",", searchParams.getDivisionQueryDetails().divisions));
            addIfPresent(headers, "invert-spc-division", searchParams.getDivisionQueryDetails().invert);
        }

        if (!ObjectUtils.isEmpty(searchParams.getPaymentMethodType())) {
            headers.put("payment-method-type", searchParams.getPaymentMethodType().stream().map(Enum::name).collect(Collectors.toList()));
        } else {
            headers.put("payment-method-type", PaymentMethodType.getDefaultPaymentMethodTypes().stream().map(Enum::name).collect(Collectors.toList()));
            headers.add("payment-method-type-include-empty", String.valueOf(true));
        }

        AmountComparator amountComparator = searchParams.getAmountComparator();
        boolean amountsDefined = amountComparator != null && searchParams.getAmount() != null;
        if (amountsDefined) {
            if (amountComparator == AmountComparator.EQUALS) {
                addIfPresent(headers, "amount", searchParams.getAmount());
            } else if (amountComparator == AmountComparator.GREATER_THAN) {
                addIfPresent(headers, "min-amount", searchParams.getAmount());
            } else if (amountComparator == AmountComparator.LESS_THAN) {
                addIfPresent(headers, "max-amount", searchParams.getAmount());
            } else if (amountComparator == AmountComparator.BETWEEN) {
                addIfPresent(headers, "min-amount", searchParams.getAmount());
                addIfPresent(headers, "max-amount", searchParams.getAmountRangeTo());
            }
        }

        if (!ObjectUtils.isEmpty(searchParams.getStatusList())) {
            headers.put("status", searchParams.getStatusList().stream().map(Enum::name).collect(Collectors.toList()));
        }

        addIfPresent(headers, "invert-status", searchParams.getInvertStatus());

        log.info("[Archived Transaction Query Rest Client] [retrieveTransactions] (GET) params: {}, headers: {}", searchParams, headers);

        List<PaymentTransactionResource> returnedResources;
        try {
            ClientResponse response = webClient.get()
                            .uri("/transactions")
                            .headers(httpHeaders -> httpHeaders.addAll(headers))
                            .accept(MediaType.APPLICATION_JSON)
                            .exchange()
                            .block();

            if (response != null) {

                log.info("\n [Archived Transaction Query Rest Client] [retrieveTransactions] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n [Archived Transaction Query Rest Client] [retrieveTransactions] (Raw Response): {}", rawResponse);

                PaymentTransactionResource[] resources = StringToResource.convert(rawResponse, PaymentTransactionResource[].class);

                returnedResources = Arrays.asList(resources);

                try {
                    log.info("\n[Archived Transaction Query Rest Client] [retrieveTransactions] (Response): Page: {} (size: {}), Count: {}, IDs: {}, Search UUID: {}, Time: {}s",
                             page,
                             pageSize,
                             returnedResources.size(),
                             returnedResources.stream().map(PaymentTransactionResource::getTransactionId).toArray(),
                             response.headers().header("search-uuid").get(0),
                             response.headers().header("search-duration").get(0)
                    );
                } catch (Exception e) {
                    log.error("Error reading response from Transaction Query: {}", (Object[]) resources, e);
                }

                log.info("\n[Archived Transaction Query Rest Client] [retrieveTransactions] (Response): {}", resources);
                List<ArchivedTransactionModel> responseTransactions = transactionQueryMapper.mapPaymentTransactionResourceListToDomain(returnedResources);

                APIResponseContainerModel<List<ArchivedTransactionModel>> transactionResults = new APIResponseContainerModel<>();
                transactionResults.setBody(responseTransactions);

                try {
                    transactionResults.setPage(Integer.parseInt(response.headers().header("page-number").get(0)));
                    transactionResults.setPageSize(Integer.parseInt(response.headers().header("page-size").get(0)));
                    transactionResults.setMaxPage(Integer.parseInt(response.headers().header("max-page").get(0)));
                    transactionResults.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                    transactionResults.setHasNextPage(Boolean.parseBoolean(response.headers().header("has-next-page").get(0)));
                    transactionResults.setHasPrevPage(Boolean.parseBoolean(response.headers().header("has-prev-page").get(0)));
                } catch (Exception e) {
                    log.error("Failed to add pagination headers to transaction results!");
                }

                return transactionResults;
            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveTransactions] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public ArchivedTransactionModel retrieveTransactionView(String transactionId ,DivisionUtility.DivisionQueryDetails divQueryDetails, Boolean invertStatus, String status) {
        try {
            HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
            addIfPresent(headers, "spc-division-numbers", String.join(",", divQueryDetails.divisions));
            addIfPresent(headers, "invert-spc-division", divQueryDetails.invert);
            addIfPresent(headers, "invert-status", invertStatus);
            addIfPresent(headers, "status", status);
            ClientResponse response = viewWebClient.get()
                    .uri("/transactions/{transactionId}", transactionId)
                    .headers(httpHeaders -> {
                                httpHeaders.putAll(headers);
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Archived Transaction Query Rest Client] [retrieveTransaction] (Status Code): {}", response.statusCode());

                String rawResponse = response.bodyToMono(String.class).block();

                if (response.statusCode().is2xxSuccessful()) {
                    log.info("\n[Archived Transaction Query Rest Client] [retrieveTransaction] (Raw Response): {}", rawResponse);

                    PaymentTransactionResource resource = StringToResource.convert(rawResponse, PaymentTransactionResource.class);

                    log.info("\n[ArchivedTransaction Query Rest Client] [retrieveTransaction] (Response): {}", resource);

                    ArchivedTransactionModel archivedTransactionModel = transactionQueryMapper.mapPaymentTransactionResourceToDomain(resource);

                    return archivedTransactionModel;
                } else if (response.statusCode().is4xxClientError()) {
                    ValidationException ex = StringToResource.convert(rawResponse, ValidationException.class);

                    if (ex != null) {
                        if (ex.getMessage().matches(".*PaymentTransaction of type.+is not supported!.*")) {
                            log.info("[Transaction Query Rest Client] [retrieveTransaction]: returning empty results instead of ValidationException: {}", ex.getMessage());
                            return null;
                        } else {
                            throw ex;
                        }
                    }
                }

                throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveTransactions] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<ArchivedTransactionsListViewModel> retrieveTransactionsView(TransactionSearchParamsModel searchParams) {
        List<ArchivedTransactionsListViewModel> responseReturned = new ArrayList<>();
        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        headers.add("only-deposits", String.valueOf(true));

        addIfPresent(headers, "min-date",
                Optional.ofNullable(searchParams.getDateRangeFrom()).map(ld -> ld.format(dtf)).orElse(null)
        );
        addIfPresent(headers, "max-date",
                Optional.ofNullable(searchParams.getDateRangeTo()).map(ld -> ld.format(dtf)).orElse(null)
        );

        addIfPresent(headers, "billing-account-number", searchParams.getBillingAccountNumber());
        addIfPresent(headers, "provider-ref-trans-id", searchParams.getProviderRefTransid());
        addIfPresent(headers, "refund-trans-id", searchParams.getRefundTransId());
        addIfPresent(headers, "first-six", searchParams.getCCFirst6());
        addIfPresent(headers, "last-four", searchParams.getLast4());
        addIfPresent(headers, "transaction-type", searchParams.getTransactionType());
        addIfPresent(headers, "sps-trans-id", searchParams.getSpsTransId());
        if(!ObjectUtils.isEmpty(searchParams.getSortBy())){
            addIfPresent(headers, "sort-fields", String.join(",", searchParams.getSortBy()));
        }
        if(!ObjectUtils.isEmpty(searchParams.getSortDirection())){
            addIfPresent(headers, "sort-directions", !searchParams.getSortDirection().isEmpty()?String.join(",", searchParams.getSortDirection()):null);
        }

        if(!ObjectUtils.isEmpty(searchParams.getSpectrumCoreDivisionId())){
            addIfPresent(headers, "spc-division-numbers", searchParams.getSpectrumCoreDivisionId());
            addIfPresent(headers, "invert-spc-division", false);
        }
        else{
            addIfPresent(headers, "spc-division-numbers", String.join(",", searchParams.getDivisionQueryDetails().divisions));
            addIfPresent(headers, "invert-spc-division", searchParams.getDivisionQueryDetails().invert);
        }

        if (!ObjectUtils.isEmpty(searchParams.getPaymentMethodType())) {
            headers.put("payment-method-type", searchParams.getPaymentMethodType().stream().map(Enum::name).collect(Collectors.toList()));
        } else {
            headers.put("payment-method-type", PaymentMethodType.getDefaultPaymentMethodTypes().stream().map(Enum::name).collect(Collectors.toList()));
            headers.add("payment-method-type-include-empty", String.valueOf(true));
        }

        AmountComparator amountComparator = searchParams.getAmountComparator();
        boolean amountsDefined = amountComparator != null && searchParams.getAmount() != null;
        if (amountsDefined) {
            if (amountComparator == AmountComparator.EQUALS) {
                addIfPresent(headers, "amount", searchParams.getAmount());
            } else if (amountComparator == AmountComparator.GREATER_THAN) {
                addIfPresent(headers, "min-amount", searchParams.getAmount());
            } else if (amountComparator == AmountComparator.LESS_THAN) {
                addIfPresent(headers, "max-amount", searchParams.getAmount());
            } else if (amountComparator == AmountComparator.BETWEEN) {
                addIfPresent(headers, "min-amount", searchParams.getAmount());
                addIfPresent(headers, "max-amount", searchParams.getAmountRangeTo());
            }
        }

        if (!ObjectUtils.isEmpty(searchParams.getStatusList())) {
            headers.put("status", searchParams.getStatusList().stream().map(Enum::name).collect(Collectors.toList()));
        }

        addIfPresent(headers, "invert-status", searchParams.getInvertStatus());
        try {
            ClientResponse response = viewWebClient.get()
                    .uri("/transactions")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();
            if (response != null) {
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n [Archived Transaction Query Rest Client] [retrieveTransactionsView] (Raw Response): {}", rawResponse);
                PaymentTransactionListViewResource[] resources = StringToResource.convert(rawResponse, PaymentTransactionListViewResource[].class);

                List<PaymentTransactionListViewResource> resourceList = Arrays.asList(resources);
                responseReturned =  creditServicesArchivedTransactionViewQueryMapper.mapPaymentTransactionViewResourceListToArchivedTransactionViewModelList(resourceList);

            }
    } catch (WebClientResponseException e) {
        throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
    }
        return responseReturned;
    }

    @Override
    public List<CreditCardChargebackModel> retrieveChargebacks(String transactionId) {
        try {
            log.info("\n[Archived Transaction Query Rest Client] [retrieveChargeback] (GET): {}", transactionId);

            ClientResponse response = webClient.get()
                    .uri("/payment-exceptions/chargebacks/{transactionId}", transactionId)
                    .headers(httpHeaders -> {
                                httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Archived Transaction Query Rest Client] [retrieveChargeback] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                log.debug("\n[Archived Transaction Query Rest Client] [retrieveChargeback] (Raw Response): {}", rawResponse);
                ChargebackRecordResource[] resource = StringToResource.convert(rawResponse, ChargebackRecordResource[].class);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveChargeback] (Response): {}", resource);
                List<CreditCardChargebackModel> chargebacks = paymentExceptionsMapper.mapChargebackRecordResourcesToModels(resource);

                return chargebacks;
            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveChargeback] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<RefundModel> retrieveRefunds(String transactionId) {
        try {
            log.info("\n[Archived Transaction Query Rest Client] [retrieveRefunds] (GET): {}", transactionId);

            ClientResponse response = webClient.get()
                    .uri("/payment-exceptions/refunds/{transactionId}", transactionId)
                    .headers(httpHeaders -> {
                                httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Archived Transaction Query Rest Client] [retrieveRefunds] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                log.debug("\n[Archived Transaction Query Rest Client] [retrieveRefunds] (Raw Response): {}", rawResponse);
                RefundRequestResource[] resource = StringToResource.convert(rawResponse, RefundRequestResource[].class);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveRefunds] (Response): {}", resource);
                List<RefundModel> refunds = paymentExceptionsMapper.mapRefundRequestResourcesToDomainRefund(resource);

                return refunds;
            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveRefunds] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public ElectronicFundsTransferReturnModel retrieveReturn(String transactionId) {
        try {
            log.info("\n[Archived Transaction Query Rest Client] [retrieveReturn] (GET): {}", transactionId);

            ClientResponse response = webClient.get()
                    .uri("/payment-exceptions/returns/{transactionId}", transactionId)
                    .headers(httpHeaders -> {
                                httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Archived Transaction Query Rest Client] [retrieveReturn] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                log.debug("\n[Archived Transaction Query Rest Client] [retrieveReturn] (Raw Response): {}", rawResponse);
                ReturnRecordResource resource = StringToResource.convert(rawResponse, ReturnRecordResource.class);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveReturn] (Response): {}", resource);
                ElectronicFundsTransferReturnModel eftReturn = paymentExceptionsMapper.mapReturnRecordResourceToDomain(resource);

                return eftReturn;
            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveReturn] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<MisappliedPaymentRequestModel> retrieveMisappliedPayments(String transactionId) {
        try {
            log.info("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPayments] (GET): {}", transactionId);

            ClientResponse response = webClient.get()
                    .uri("/payment-exceptions/misapplied-payments/{transactionId}", transactionId)
                    .headers(httpHeaders -> {
                                httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPayments] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                log.debug("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPayments] (Raw Response): {}", rawResponse);
                MisappliedPaymentRequestResource[] resource = StringToResource.convert(rawResponse, MisappliedPaymentRequestResource[].class);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPayments] (Response): {}", resource);
                List<MisappliedPaymentRequestModel> misappliedPayments = paymentExceptionsMapper.mapMisappliedPaymentRequestResourcesToModels(resource);

                return misappliedPayments;
            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPayments] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    @RestClientOperation(httpMethod = HttpMethod.GET, endpoint = "/related-payments", description = "Search for related payments for a PM (cardToken={cardToken}, accountNumber={accountNumber}, routingNumber={routingNumber}, isFailedPending={isFailedPending})")
    public APIResponseContainerModel<List<ArchivedTransactionModel>> retrieveRelatedPayments(String spmId, String cardToken, String accountNumber, String routingNumber, boolean isFailedPending) {

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
        addIfPresent(headers, "spm-id", spmId);
        addIfPresent(headers, "card-token", cardToken);
        addIfPresent(headers, "account-number", accountNumber);
        addIfPresent(headers, "routing-number", routingNumber);
        addIfPresent(headers, "failed-pending", isFailedPending);

        // related payments will not be paginated on the frontend, but the API endpoint should be paginated, and we will specify page 1 of with a huge page size to circumvent the pagination
        headers.add("page-number", "1");
        headers.add("page-size", serviceConfigPropertyHelperServices.getPropertyValueWithPropertyName("query.relatedPayments.maxRows"));

        List<com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.PaymentTransactionResource> returnedResources;
        try {
            ClientResponse response = webClient.get()
                    .uri("/transactions/related-payments")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Transaction Query Rest Client] [retrieveRelatedPayments] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Transaction Query Rest Client] [retrieveRelatedPayments] (Raw Response): {}", rawResponse);

                com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.PaymentTransactionResource[] resources = StringToResource.convert(rawResponse, com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.PaymentTransactionResource[].class);

                returnedResources = Arrays.asList(resources);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveRelatedPayments] (Response): {}", resources);
                List<ArchivedTransactionModel> responseTransactions = transactionQueryMapper.mapPaymentTransactionResourceListToDomain(returnedResources);
                //log.info("\n[Transaction Query Rest Client] [retrieveTransaction] (Mapped Response): {}", resource);

                APIResponseContainerModel<List<ArchivedTransactionModel>> transactionResults = new APIResponseContainerModel<>();
                transactionResults.setBody(responseTransactions);

                try {
                    transactionResults.setPage(Integer.parseInt(response.headers().header("page-number").get(0)));
                    transactionResults.setPageSize(Integer.parseInt(response.headers().header("page-size").get(0)));
                    transactionResults.setMaxPage(Integer.parseInt(response.headers().header("max-page").get(0)));
                    transactionResults.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                    transactionResults.setHasNextPage(Boolean.parseBoolean(response.headers().header("has-next-page").get(0)));
                    transactionResults.setHasPrevPage(Boolean.parseBoolean(response.headers().header("has-prev-page").get(0)));
                } catch (Exception ex) {
                    log.error("Failed to add pagination headers to related payments results!");
                }

                return transactionResults;
            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveRelatedPayments] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException ex) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        }
    }

    @Override
    @RestClientOperation(httpMethod = HttpMethod.GET, endpoint = "/related-payments", description = "Search for related payments for a PM (cardToken={cardToken}, accountNumber={accountNumber}, routingNumber={routingNumber}, isFailedPending={isFailedPending})")
    public APIResponseContainerModel<List<ArchivedTransactionsListViewModel>> retrieveRelatedPaymentsView(String cardToken, String accountNumber, String routingNumber, boolean isFailedPending) {
        List<ArchivedTransactionsListViewModel> responseReturned = new ArrayList<>();
        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
        addIfPresent(headers, "card-token", cardToken);
        addIfPresent(headers, "account-number", accountNumber);
        addIfPresent(headers, "routing-number", routingNumber);
        addIfPresent(headers, "failed-pending", isFailedPending);
        try {

            ClientResponse response = viewWebClient.get()
                    .uri("/transactions/related-payments")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n [Archived Transaction Query Rest Client] [retrieveRelatedPaymentsView] (Raw Response): {}", rawResponse);
                PaymentTransactionListViewResource[] resources = StringToResource.convert(rawResponse, PaymentTransactionListViewResource[].class);

                List<PaymentTransactionListViewResource> resourceList = Arrays.asList(resources);
                responseReturned =  creditServicesArchivedTransactionViewQueryMapper.mapPaymentTransactionViewResourceListToArchivedTransactionViewModelList(resourceList);

            }
        } catch (WebClientResponseException ex) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        }
        APIResponseContainerModel<List<ArchivedTransactionsListViewModel>> transactionResults = new APIResponseContainerModel<>();
        transactionResults.setBody(responseReturned);
        return transactionResults;
    }


    @Override
    public List<MisappliedPaymentTasksResource> getMisappliedPaymentMyTasks(TaskStatus status) {
        try {
            String userId = authHandler.getCurrentUserId();
            log.info("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsMyTasks] (GET): Status: {}, userId: {} ", status, userId);

            HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
            if(status == TaskStatus.COMPLETED){
               addIfPresent(headers, "statuses", PaymentExceptionStatus.COMPLETE);
            }
            else if(status == TaskStatus.TODO){
                addIfPresent(headers,"statuses", PaymentExceptionStatus.PENDING_APPROVAL);
            }
            else if(status == TaskStatus.ALL)
            {
                addIfPresent(headers, "statuses", String.join(",",Arrays.stream(PaymentExceptionStatus.values()).map(Enum::toString).collect(Collectors.toList())));
            }

            addIfPresent(headers, "userId", userId);

            ClientResponse response = viewWebClient.get()
                    .uri("/payment-exceptions/misapplied-payments/my-tasks")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsMyTasks] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                log.debug("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsMyTasks] (Raw Response): {}", rawResponse);
                MisappliedPaymentTasksResource[] resources = StringToResource.convert(rawResponse, MisappliedPaymentTasksResource[].class);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsMyTasks] (Response): {}", resources);

                return Arrays.asList(resources);

            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsMyTasks] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<MisappliedPaymentTasksResource> getMisappliedPaymentPendingApprovals(ApprovalStatus status) {
        try {
            log.info("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsPendingApprovals] (GET): Status: {} ", status);

            HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
            if(status == ApprovalStatus.APPROVED){
                addIfPresent(headers, "statuses", PaymentExceptionStatus.APPROVED);
            }
            else if(status == ApprovalStatus.PENDING){
                addIfPresent(headers,"statuses", PaymentExceptionStatus.PENDING_APPROVAL);
            }
            else if(status == ApprovalStatus.REJECTED){
                addIfPresent(headers, "statuses", PaymentExceptionStatus.REJECTED);
            }
            else if(status == ApprovalStatus.COMPLETED){
                addIfPresent(headers, "statuses", String.join(",", PaymentExceptionStatus.completeStatuses().stream().map(Enum::toString).collect(Collectors.toList())));
            }
            else if(status == ApprovalStatus.ALL)
            {
                addIfPresent(headers, "statuses", String.join(",",Arrays.stream(PaymentExceptionStatus.values()).map(Enum::toString).collect(Collectors.toList())));
            }

            ClientResponse response = viewWebClient.get()
                    .uri("/payment-exceptions/misapplied-payments/pending-approvals")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsPendingApprovals] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                log.debug("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsPendingApprovals] (Raw Response): {}", rawResponse);
                MisappliedPaymentTasksResource[] resources = StringToResource.convert(rawResponse, MisappliedPaymentTasksResource[].class);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsPendingApprovals] (Response): {}", resources);

                return Arrays.asList(resources);

            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveMisappliedPaymentsPendingApprovals] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<RefundTasksResource> getRefundsMyTasks(TaskStatus status) {
        try {
            String userId = authHandler.getCurrentUserId();
            log.info("\n[Archived Transaction Query Rest Client] [retrieveRefundsMyTasks] (GET): Status: {}, userId: {} ", status, userId);

            HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
            if(status == TaskStatus.ALL)
            {
                addIfPresent(headers, "statuses", String.join(",",Arrays.stream(PaymentExceptionStatus.values()).map(Enum::toString).collect(Collectors.toList())));
            }

            addIfPresent(headers, "userId", userId);

            ClientResponse response = viewWebClient.get()
                    .uri("/payment-exceptions/refunds/my-tasks")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Archived Transaction Query Rest Client] [retrieveRefundsMyTasks] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                log.debug("\n[Archived Transaction Query Rest Client] [retrieveRefundsMyTasks] (Raw Response): {}", rawResponse);
                RefundTasksResource[] resources = StringToResource.convert(rawResponse, RefundTasksResource[].class);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveRefundsMyTasks] (Response): {}", resources);

                return Arrays.asList(resources);

            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveRefundsMyTasks] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<RefundTasksResource> getRefundsPendingApprovals(ApprovalStatus status, DivisionUtility.DivisionQueryDetails divisionQueryDetails) {
        try {
            log.info("\n[Archived Transaction Query Rest Client] [retrieveRefundsPendingApprovals] (GET): Status: {} ", status);

            List<PaymentExceptionStatus> statuses = new ArrayList<>();
            List<PaymentExceptionStatus> reversalStatuses = new ArrayList<>();
            HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
            if(status == ApprovalStatus.PENDING){
                statuses.add(PaymentExceptionStatus.PENDING_APPROVAL);
                reversalStatuses.add(PaymentExceptionStatus.PENDING_APPROVAL);
            }
            else if(status == ApprovalStatus.REJECTED){
                statuses.add(PaymentExceptionStatus.REJECTED);
                reversalStatuses.add(PaymentExceptionStatus.REJECTED);
            }
            else if(status == ApprovalStatus.COMPLETED){
                statuses.add(PaymentExceptionStatus.REJECTED);
                statuses.add(PaymentExceptionStatus.APPROVED);
                statuses.addAll(PaymentExceptionStatus.completeStatuses());
                reversalStatuses.add(PaymentExceptionStatus.APPROVED);
                reversalStatuses.add(PaymentExceptionStatus.REJECTED);
                reversalStatuses.add(PaymentExceptionStatus.COMPLETE);
            }
            else if(status == ApprovalStatus.ALL)
            {
                statuses.add(PaymentExceptionStatus.PENDING_APPROVAL);
                statuses.add(PaymentExceptionStatus.REJECTED);
                statuses.add(PaymentExceptionStatus.APPROVED);
                statuses.addAll(PaymentExceptionStatus.completeStatuses());

                reversalStatuses.add(PaymentExceptionStatus.PENDING_APPROVAL);
                reversalStatuses.add(PaymentExceptionStatus.REJECTED);
                reversalStatuses.add(PaymentExceptionStatus.APPROVED);
                reversalStatuses.add(PaymentExceptionStatus.COMPLETE);
                //addIfPresent(headers, "statuses", String.join(",",Arrays.stream(PaymentExceptionStatus.values()).map(Enum::toString).collect(Collectors.toList())));
            }

            addIfPresent(headers, "statuses", String.join(",", statuses.stream().map(Enum::toString).collect(Collectors.toList())));
            addIfPresent(headers, "reversalStatuses", String.join(",", reversalStatuses.stream().map(Enum::toString).collect(Collectors.toList())));

            addIfPresent(headers,"spc-division-numbers",String.join(",",divisionQueryDetails.divisions));
            addIfPresent(headers,"invert",divisionQueryDetails.invert);


            ClientResponse response = viewWebClient.get()
                    .uri("/payment-exceptions/refunds/pending-approvals")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Archived Transaction Query Rest Client] [retrieveRefundsPendingApprovals] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                log.debug("\n[Archived Transaction Query Rest Client] [retrieveRefundsPendingApprovals] (Raw Response): {}", rawResponse);
                RefundTasksResource[] resources = StringToResource.convert(rawResponse, RefundTasksResource[].class);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveRefundsPendingApprovals] (Response): {}", resources);

                return Arrays.asList(resources);

            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveRefundsPendingApprovals] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<RefundTasksResource> getRefundsExceptions(ExceptionStatus status, DivisionUtility.DivisionQueryDetails divisionQueryDetails) {
        try {
            log.info("\n[Archived Transaction Query Rest Client] [retrieveRefundsPendingApprovals] (GET): Status: {} ", status);

            HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

            Function<UriBuilder, URI> BuildUrl = (UriBuilder builder) -> {
                builder = builder.path("/payment-exceptions/refunds/exceptions");

                boolean resolvedState;
                if (status == ExceptionStatus.UNHANDLED) {
                    resolvedState = false;
                } else if (status == ExceptionStatus.HANDLED) {
                    resolvedState = true;
                } else {
                    return builder.build(); // Default to all
                }

                return builder.queryParam("resolved", resolvedState).build();
            };

            addIfPresent(headers,"spc-division-numbers",String.join(",",divisionQueryDetails.divisions));
            addIfPresent(headers,"invert",divisionQueryDetails.invert);


            ClientResponse response = viewWebClient.get()
                    .uri(BuildUrl)
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Archived Transaction Query Rest Client] [retrieveRefundsExceptions] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                log.debug("\n[Archived Transaction Query Rest Client] [retrieveRefundsExceptions] (Raw Response): {}", rawResponse);
                RefundTasksResource[] resources = StringToResource.convert(rawResponse, RefundTasksResource[].class);

                log.info("\n[Archived Transaction Query Rest Client] [retrieveRefundsExceptions] (Response): {}", resources);

                return Arrays.asList(resources);

            } else {
                log.error("\n[Archived Transaction Query Rest Client] [retrieveRefundsExceptions] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    private void addIfPresent(HttpHeaders headers, String header, Object value) {
        if (isEmpty(value)) return;
        headers.add(header, value.toString());
        log.info("\n[HEADER]: {} ==> {}", header, value.toString());
    }
}
