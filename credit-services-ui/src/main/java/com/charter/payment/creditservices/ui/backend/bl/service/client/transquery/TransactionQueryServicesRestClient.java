package com.charter.payment.creditservices.ui.backend.bl.service.client.transquery;

import com.charter.payment.bl.common.rest.PaymentRestClientHelper;
import com.charter.payment.bl.common.rest.PaymentRestErrorHelper;


import com.charter.payment.bl.common.rest.annotation.HttpMethod;
import com.charter.payment.bl.common.rest.annotation.RestClient;
import com.charter.payment.bl.common.rest.annotation.RestClientOperation;
import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.common.Service;
import com.charter.payment.common.exception.NotFoundException;
import com.charter.payment.common.exception.SystemException;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.APIResponseContainerModel;
import com.charter.payment.creditservices.ui.backend.api.model.TransactionModel;
import com.charter.payment.creditservices.ui.backend.api.model.TransactionSearchParamsModel;
import com.charter.payment.creditservices.ui.backend.api.model.constants.AmountComparator;
import com.charter.payment.creditservices.ui.backend.bl.logging.StringToResource;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesRestErrorHelper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.*;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.mapper.CreditServicesTransactionQueryMapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.charter.payment.creditservices.ui.backend.bl.service.client.TransactionUtility.validateRetrievedTransaction;
import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@RestClient(thisService = Service.CREDIT_SERVICES_UI, clientOf = Service.TRANSACTION_QUERY)
@Component( value = "CreditServicesBLTransactionQueryServicesRestClient" )
public class TransactionQueryServicesRestClient implements TransactionQueryServices {
    private final String transactionQueryApiUrl;
    private final int defaultPageSize;
    private final WebClient webClient;
    private final String resourceName = "transaction-query-api";
    private final CreditServicesTransactionQueryMapper mapper;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-M-d");
    private final ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServices;


    @Autowired
    public TransactionQueryServicesRestClient(WebClient.Builder builder,
                                              CreditServicesUIBackendProperties properties,
                                              CreditServicesTransactionQueryMapper mapper,
                                              ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServices
    ){
        this.defaultPageSize = properties.getPagination().getDefaultPageSize();
        this.transactionQueryApiUrl = properties.getTransQueryApiUrl();
        this.webClient = builder.baseUrl(this.transactionQueryApiUrl).build();
        this.mapper = mapper;
        this.serviceConfigPropertyHelperServices = serviceConfigPropertyHelperServices;
    }

    @Override
    public APIResponseContainerModel<List<TransactionModel>> retrieveTransactions(TransactionSearchParamsModel searchParams, Integer page, Integer pageSize) {
        /**
         *     TODO
         *      private String sortBy;
         *      private String sortDirection;
         */

        if (!ObjectUtils.isEmpty(searchParams.getSpsTransId())) {
            APIResponseContainerModel<List<TransactionModel>> containerModel = new APIResponseContainerModel<>();
            List<TransactionModel> transaction = new ArrayList<>();
            TransactionModel retrievedTrans = retrieveTransaction(searchParams.getSpsTransId());
            if(retrievedTrans != null) {
                boolean isValidTrans = validateRetrievedTransaction(retrievedTrans, searchParams.getDivisionQueryDetails());
                if(isValidTrans)
                {
                    transaction.add(retrievedTrans);
                }
            }

            containerModel.setBody(transaction);
            containerModel.setPage(1);
            containerModel.setPageSize(defaultPageSize);
            containerModel.setTotalResults(ObjectUtils.isEmpty(transaction) ? 0:1);
            containerModel.setHasPrevPage(false);
            containerModel.setHasNextPage(false);
            containerModel.setMaxPage(1);

            return containerModel;
        } else if (!ObjectUtils.isEmpty(searchParams.getRefundTransId())) {
            APIResponseContainerModel<List<TransactionModel>> containerModel = new APIResponseContainerModel<>();
            List<TransactionModel> transaction = new ArrayList<>();
            TransactionModel retrievedTrans = retrieveTransactionByRefundTransId(searchParams.getRefundTransId());
            if (retrievedTrans != null) {

                boolean isValidTrans = validateRetrievedTransaction(retrievedTrans, searchParams.getDivisionQueryDetails());
                if(isValidTrans)
                {
                    transaction.add(retrievedTrans);
                }
            }

            containerModel.setBody(transaction);
            containerModel.setPage(1);
            containerModel.setPageSize(defaultPageSize);
            containerModel.setTotalResults(ObjectUtils.isEmpty(transaction) ? 0:1);
            containerModel.setHasPrevPage(false);
            containerModel.setHasNextPage(false);
            containerModel.setMaxPage(1);

            return containerModel;
        } else if (!ObjectUtils.isEmpty(searchParams.getProviderRefTransid())) {
            APIResponseContainerModel<List<TransactionModel>> containerModel = new APIResponseContainerModel<>();
            List<TransactionModel> transaction = new ArrayList<>();
            TransactionModel retrievedTrans = retrieveTransactionByProviderRefTransId(searchParams.getProviderRefTransid());
            if (retrievedTrans != null) {
                boolean isValidTrans = validateRetrievedTransaction(retrievedTrans, searchParams.getDivisionQueryDetails());
                if(isValidTrans)
                {
                    transaction.add(retrievedTrans);
                }
            }

            containerModel.setBody(transaction);
            containerModel.setPage(1);
            containerModel.setPageSize(defaultPageSize);
            containerModel.setTotalResults(ObjectUtils.isEmpty(transaction) ? 0:1);
            containerModel.setHasPrevPage(false);
            containerModel.setHasNextPage(false);
            containerModel.setMaxPage(1);

            return containerModel;
        }

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        // We need both page and pageSize for either of these headers to be useful
        if (page != null && pageSize != null) {
            headers.add("page-number", String.valueOf(page));
            headers.add("page-size", String.valueOf(pageSize));
        }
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

        headers.put("status", Collections.singletonList(PaymentTransactionStatusResource.COMPLETE.name()));

        addIfPresent(headers, "sort-fields", String.join(",", searchParams.getSortBy()));
        addIfPresent(headers, "sort-directions", String.join(",", searchParams.getSortDirection()));

        log.info("[Transaction Query Rest Client] [retrieveTransactions] (GET) params: {}, headers: {}", searchParams, headers);

        List<PaymentTransactionResource> returnedResources;
        try {
            ClientResponse response = webClient.get()
                            .uri("/transactions")
                            .headers(httpHeaders -> httpHeaders.addAll(headers))
                            .accept(MediaType.APPLICATION_JSON)
                            .exchange()
                            .block();

            if (response != null) {

                log.info("\n[Transaction Query Rest Client] [retrieveTransactions] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Transaction Query Rest Client] [retrieveTransactions] (Raw Response): {}", rawResponse);

                PaymentTransactionResource[] resources = StringToResource.convert(rawResponse, PaymentTransactionResource[].class);

                returnedResources = Arrays.asList(resources);

                try {
                    log.info("\n[Transaction Query Rest Client] [retrieveTransactions] (Response): Page: {} (size: {}), Count: {}, IDs: {}, Search UUID: {}, Time: {}s",
                             page,
                             pageSize,
                             returnedResources.size(),
                             returnedResources.stream().map(PaymentTransactionResource::getTransactionId).toArray(),
                             response.headers().header("search-uuid").get(0),
                             response.headers().header("search-duration").get(0)
                    );
                } catch (Exception ex) {
                    log.error("Error reading response from Transaction Query: {}", (Object[]) resources, ex);
                }

                log.info("\n[Transaction Query Rest Client] [retrieveTransactions] (Response): {}", resources);
                List<TransactionModel> responseTransactions = mapper.mapPaymentTransactionResourceListToDomain(returnedResources);
                //log.info("\n[Transaction Query Rest Client] [retrieveTransaction] (Mapped Response): {}", resource);

                APIResponseContainerModel<List<TransactionModel>> transactionResults = new APIResponseContainerModel<>();
                transactionResults.setBody(responseTransactions);

                try {
                    transactionResults.setPage(Integer.parseInt(response.headers().header("page-number").get(0)));
                    transactionResults.setPageSize(Integer.parseInt(response.headers().header("page-size").get(0)));
                    transactionResults.setMaxPage(Integer.parseInt(response.headers().header("max-page").get(0)));
                    transactionResults.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                    transactionResults.setHasNextPage(Boolean.parseBoolean(response.headers().header("has-next-page").get(0)));
                    transactionResults.setHasPrevPage(Boolean.parseBoolean(response.headers().header("has-prev-page").get(0)));
                } catch (Exception ex) {
                    log.error("Failed to add pagination headers to transaction results!");
                }

                return transactionResults;
            } else {
                log.error("\n[Transaction Query Rest Client] [retrieveTransaction] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException ex) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        }
    }

    @Override
    public TransactionModel retrieveTransaction(String transactionId) {
        try {

            log.info("\n[Transaction Query Rest Client] [retrieveTransaction] (GET): {}", transactionId);

            ClientResponse response = webClient.get()
            //PaymentTransactionResource resource = webClient.get()
                    .uri("/transactions/{transactionId}", transactionId)
                    .headers(httpHeaders -> {
                                httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    //.retrieve()
                    //.bodyToMono(PaymentTransactionResource.class)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Transaction Query Rest Client] [retrieveTransaction] (Status Code): {}", response.statusCode());

                String rawResponse = response.bodyToMono(String.class).block();

                if (response.statusCode().is2xxSuccessful()) {
                    log.info("\n[Transaction Query Rest Client] [retrieveTransaction] (Raw Response): {}", rawResponse);

                    PaymentTransactionResource resource = StringToResource.convert(rawResponse, PaymentTransactionResource.class);

                    log.info("\n[Transaction Query Rest Client] [retrieveTransaction] (Response): {}", resource);
                    TransactionModel responseTransaction = mapper.mapPaymentTransactionResourceToDomain(resource);

                    return responseTransaction;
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
                log.error("\n[Transaction Query Rest Client] [retrieveTransaction] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException ex) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        }catch (ValidationException ex){
            log.info("[Transaction Query Rest Client] [retrieveTransaction]: returning empty results instead of ValidationException: {}", ex.getMessage());
            return null;
        }
    }

    @Override
    public List<TransactionModel> retrieveTransactions(List<String> transactionIds) {
        try {

            log.info("\n[Transaction Query Rest Client] [retrieveTransactions] (GET): {}", transactionIds);
            ClientResponse clientResponse = webClient.post().
                    uri("/transactions").
                    headers(httpHeaders -> {
                        httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                    }).
                    bodyValue(transactionIds.toArray()).
                    accept(MediaType.APPLICATION_JSON).
                    exchange().block();
            if (clientResponse != null) {
                log.info("\n[Transaction Query Rest Client] [retrieveTransactions] (Status Code): {}", clientResponse.statusCode());
                String rawResponse = clientResponse.bodyToMono(String.class).block();

                if (clientResponse.statusCode().is2xxSuccessful()) {
                    log.info("\n[Transaction Query Rest Client] [retrieveTransactions] (Raw Response): {}", rawResponse);
                    PaymentTransactionResource[] resources = StringToResource.convert(rawResponse, PaymentTransactionResource[].class);
                    List<PaymentTransactionResource> returnedResources = Arrays.asList(resources);
                    List<TransactionModel> responseTransactions = mapper.mapPaymentTransactionResourceListToDomain(returnedResources);
                    return responseTransactions;
                } else if (clientResponse.statusCode().is4xxClientError()) {
                    ValidationException ex = StringToResource.convert(rawResponse, ValidationException.class);

                    if (ex != null) {
                        if (ex.getMessage().matches(".*PaymentTransaction of type.+is not supported!.*")) {
                            log.info("[Transaction Query Rest Client] [retrieveTransactions]: returning empty results instead of ValidationException: {}", ex.getMessage());
                            return null;
                        } else {
                            throw ex;
                        }
                    }
                    throw CreditServicesRestErrorHelper.handleResponseException(clientResponse.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.error("\n[Transaction Query Rest Client] [retrieveTransaction] (ERROR): Response was null");
                return null;
            }

        } catch (WebClientResponseException ex) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        } catch (ValidationException ex) {
            log.info("[Transaction Query Rest Client] [retrieveTransactions]: returning empty results instead of ValidationException: {}", ex.getMessage());
        }
        return null;
    }

    @Override
    public TransactionModel retrieveTransactionByRefundTransId(String refundTransactionId) {
        try {

            log.info("\n[Transaction Query Rest Client] [retrieveTransactionByRefundTransId] (GET): {}", refundTransactionId);

            ClientResponse response = webClient.get()
                    .uri("/transactions/by-refund/{refundTransactionId}", refundTransactionId)
                    .headers(httpHeaders -> {
                                httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Transaction Query Rest Client] [retrieveTransactionByRefundTransId] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                PaymentTransactionResource resource = StringToResource.convert(rawResponse, PaymentTransactionResource.class);
                return mapper.mapPaymentTransactionResourceToDomain(resource);

            } else {
                log.error("\n[Transaction Query Rest Client] [retrieveTransactionByRefundTransId] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException ex) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        }
    }

    @Override
    public TransactionModel retrieveTransactionByProviderRefTransId(String providerRefTransactionId) {
        try {

            log.info("\n[Transaction Query Rest Client] [retrieveTransactionByProviderRefTransId] (GET): {}", providerRefTransactionId);

            ClientResponse response = webClient.get()
                    .uri("/transactions/by-provider-ref-trans-id/{providerRefTransactionId}", providerRefTransactionId)
                    .headers(httpHeaders -> {
                                httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Transaction Query Rest Client] [retrieveTransactionByProviderRefTransId] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();

                PaymentTransactionResource resource = StringToResource.convert(rawResponse, PaymentTransactionResource.class);
                return mapper.mapPaymentTransactionResourceToDomain(resource);

            } else {
                log.error("\n[Transaction Query Rest Client] [retrieveTransactionByProviderRefTransId] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException ex) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        }
    }

    @Override
    public TransactionModel retrieveTransactionByAuthId(String authId) {
        try {
            log.info("\n[Transaction Query Rest Client] [retrieveTransactionByAuthId] (GET): {}", authId);

            HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
            headers.add("auth-transaction-id", authId);
            headers.add("only-deposits", String.valueOf(true));

            PaymentTransactionResource[] resources = webClient.get()
                    .uri("/transactions")
                    .headers(httpHeaders -> httpHeaders.putAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(PaymentTransactionResource[].class)
                    .block();

            PaymentTransactionResource resource;
            if (resources != null && resources.length == 1) {
                resource = resources[0];
            } else {
                log.info("\n[Transaction Query Rest Client] [retrieveTransactionByAuthId] (Response): (null)");
                return null;
            }

            log.info("\n[Transaction Query Rest Client] [retrieveTransactionByAuthId] (Response): {}", resource);
            TransactionModel responseTransaction = mapper.mapPaymentTransactionResourceToDomain(resource);
            //log.info("\n[Transaction Query Rest Client] [retrieveTransaction] (Mapped Response): {}", resource);

            return responseTransaction;
        } catch (WebClientResponseException ex) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        }
    }

    @Override
    @RestClientOperation(httpMethod = HttpMethod.GET, endpoint = "/related-payments", description = "Search for related payments for a PM (cardToken={cardToken}, accountNumber={accountNumber}, routingNumber={routingNumber})")
    public APIResponseContainerModel<List<TransactionModel>> retrieveRelatedPayments(String cardToken, String accountNumber, String routingNumber) {

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
        addIfPresent(headers, "card-token", cardToken);
        addIfPresent(headers, "account-number", accountNumber);
        addIfPresent(headers, "routing-number", routingNumber);

        // related payments will not be paginated on the frontend, but the API endpoint should be paginated, and we will specify page 1 of with a huge page size to circumvent the pagination
        headers.add("page-number", "1");
        headers.add("page-size", serviceConfigPropertyHelperServices.getPropertyValueWithPropertyName("query.relatedPayments.maxRows"));

        List<PaymentTransactionResource> returnedResources;
        try {
            ClientResponse response = webClient.get()
                    .uri("/related-payments")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {

                log.info("\n[Transaction Query Rest Client] [retrieveRelatedPayments] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Transaction Query Rest Client] [retrieveRelatedPayments] (Raw Response): {}", rawResponse);

                PaymentTransactionResource[] resources = StringToResource.convert(rawResponse, PaymentTransactionResource[].class);

                returnedResources = Arrays.asList(resources);

                log.info("\n[Transaction Query Rest Client] [retrieveRelatedPayments] (Response): {}", resources);
                List<TransactionModel> responseTransactions = mapper.mapPaymentTransactionResourceListToDomain(returnedResources);
                //log.info("\n[Transaction Query Rest Client] [retrieveTransaction] (Mapped Response): {}", resource);

                APIResponseContainerModel<List<TransactionModel>> transactionResults = new APIResponseContainerModel<>();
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
                log.error("\n[Transaction Query Rest Client] [retrieveRelatedPayments] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException ex) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        }
    }

    public String getStateAbbreviationByTransactionId(String transactionId) throws SystemException {
        try {
            log.info("Fetching state abbreviation for transaction ID: " + transactionId);
            String resultResource = webClient
                    .get()
                    .uri("/service-address-for-payment/{id}", transactionId)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("resultResource = " + resultResource);
            if (isEmpty(resultResource)) {
                throw new NotFoundException("PaymentTransaction", transactionId);
            }

            return resultResource;
        } catch (WebClientResponseException ex) {
            log.error("Unable to locate service address for transaction ID: " + transactionId);
            throw PaymentRestErrorHelper.handleWebClientResponseException(ex, resourceName);
        }
    }

    private void addIfPresent(HttpHeaders headers, String header, Object value) {
        if (isEmpty(value)) return;
        headers.add(header, value.toString());
        log.info("\n[HEADER]: {} ==> {}", header, value.toString());
    }
}
