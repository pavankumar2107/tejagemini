package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query;

import com.charter.payment.bl.common.rest.PaymentRestClientHelper;
import com.charter.payment.bl.common.rest.PaymentRestErrorHelper;
import com.charter.payment.bl.common.rest.annotation.HttpMethod;
import com.charter.payment.bl.common.rest.annotation.RestClient;
import com.charter.payment.bl.common.rest.annotation.RestClientOperation;
import com.charter.payment.common.Service;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;

import com.charter.payment.creditservices.ui.backend.bl.logging.StringToResource;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesRestErrorHelper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.mapper.CreditsQueryServicesMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.*;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.charter.payment.creditservices.ui.backend.api.model.constants.TaskStatus.*;
import static com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.PaymentExceptionsStatusResource.*;
import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * CreditsQueryServicesRestClient
 */

@Slf4j
@RestClient(thisService = Service.CREDIT_SERVICES_UI, clientOf = Service.PE_QUERY)
@Component
public class CreditsQueryServicesRestClient implements CreditsQueryServices {
    private final WebClient client;
    private final String resourceName = "credit-services-query-api";
    private final CreditsQueryServicesMapper mapper;
    private final CreditServicesAuthenticationHandler authHandler;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-M-d");

    @Autowired
    public CreditsQueryServicesRestClient(WebClient.Builder builder, CreditServicesUIBackendProperties properties,
                                          CreditsQueryServicesMapper mapper, CreditServicesAuthenticationHandler authHandler)
    {
        this.mapper = mapper;
        this.client = builder.baseUrl(properties.getCreditServicesQueryApiUrl()).build();
        this.authHandler = authHandler;
    }

    @Override
    public List<AttachmentModel> getAttachments(String refundRequestId) {
        try {
            AttachmentResource[] resources = client.get()
                    .uri("/refunds/{refundRequestId}/attachments", refundRequestId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(AttachmentResource[].class)
                    .block();

            log.info("TEST: " + Arrays.toString(resources));

            return mapper.mapAttachmentResourcesToAttachmentModels(resources);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<AttachmentModel> getAttachmentsByAssociatedEntityId(String associatedEntityId) {
        try {
            AttachmentResource[] resources = client.get()
                    .uri("/attachments/{associatedEntityId}", associatedEntityId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(AttachmentResource[].class)
                    .block();

            log.info("TEST: " + Arrays.toString(resources));

            return mapper.mapAttachmentResourcesToAttachmentModels(resources);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public AttachmentDataModel getAttachment(String refundRequestId, String attachmentId) {
        try {
            ClientResponse response = client.get()
                    .uri("/refunds/attachments/{attachmentId}", attachmentId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response == null) {
                log.warn("No attachment found with ID: {}", attachmentId);
                return null;
            }

            byte[] resource = response
                    .bodyToMono(byte[].class)
                    .block();

            log.info("Retrieved Attachment: " + Arrays.toString(resource));

            AttachmentDataModel attachment = new AttachmentDataModel();
            attachment.setData(resource);
            attachment.setContentTypeHeader(response.headers().header(HttpHeaders.CONTENT_TYPE).get(0));
            attachment.setContentDispositionHeader(response.headers().header(HttpHeaders.CONTENT_DISPOSITION).get(0));

            return attachment;
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<LogModel> getLogs(String refundRequestId) {
        try {
            RequestLogResource[] resources = client.get()
                    .uri("/refunds/{refundRequestId}/logs", refundRequestId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(RequestLogResource[].class)
                    .block();

            log.info("Retrieved Logs: " + Arrays.toString(resources));

            return mapper.mapRequestLogResourcesToLogModels(resources);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    public List<RequestLogResource> getUnmappedLogs(String refundRequestId) {
        try {
            RequestLogResource[] resources = client.get()
                    .uri("/refunds/{refundRequestId}/logs", refundRequestId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(RequestLogResource[].class)
                    .block();

            log.info("Retrieved Unapped Logs: " + Arrays.toString(resources));

            if (resources == null) {
                return new ArrayList<>();
            }
            return Arrays.asList(resources);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public Map<String, Map<String, RefundModel>> getRefundsByOriginalDepositTransactionId(List<String> originalDepositIds) {
        log.info("\n[Payment Exceptions Query Rest Client] [getRefundsByOriginalDepositTransactionId] (GET): {}", originalDepositIds);

        long start = System.currentTimeMillis();

        try {
            RefundRequestResource[] resources = Optional.ofNullable(
                client.get()
                    .uri(uriBuilder ->
                                uriBuilder
                                        .path("/refunds/originalDeposits")
                                        .queryParam("originalDepositIds", originalDepositIds.toArray())
                                        .build()
                    )
                    .headers(httpHeaders -> {
                                httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                                //httpHeaders.add("status", "COMPLETE");
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(RefundRequestResource[].class)
                    .block()
            ).orElse(new RefundRequestResource[]{});

            log.info("\n[Payment Exceptions Query Rest Client] [getRefundsByOriginalDepositTransactionId] (Response): {} resources, IDs: {}, Time: {}s",
                     resources.length,
                     Arrays.stream(resources).map(RefundRequestResource::getRefundRequestId).toArray(),
                     (System.currentTimeMillis() - start) / 1000
            );

            return mapper.mapRefundRequestResourceMapToDomain(resources);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }


    @Override
    public List<PaymentExceptionModel> getPaymentExceptionsByOriginalDepositTransactionIds(List<String> originalDepositIds) {
        log.info("\n[Payment Exceptions Query Rest Client] [getPaymentExceptionsByOriginalDepositTransactionIds] (GET): {}", originalDepositIds);

        long start = System.currentTimeMillis();

        try {
            PaymentExceptionResource[] resources = Optional.ofNullable(
                    client.post()
                            .uri(uriBuilder ->
                                    uriBuilder
                                            .path("/originalDeposits")
                                            .build()
                            )
                            .headers(httpHeaders -> {
                                        httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                                    }
                            )
                            .bodyValue(originalDepositIds.toArray())
                            .accept(MediaType.APPLICATION_JSON)
                            .retrieve()
                            .bodyToMono(PaymentExceptionResource[].class)
                            .block()
            ).orElse(new PaymentExceptionResource[]{});

            log.info("\n[Payment Exceptions Query Rest Client] [getPaymentExceptionsByOriginalDepositTransactionIds] (Response): {} resources, IDs: {}, Time: {}s",
                    resources.length,
                    Arrays.stream(resources).map(PaymentExceptionResource::getClass).toArray(),
                    (System.currentTimeMillis() - start) / 1000
            );

            return mapper.mapPaymentExceptionResourcesToModels(resources);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<RefundModel> getRefundsByOriginalDepositTransactionId(String originalDepositId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getRefundsByOriginalDepositTransactionId] (GET): {}", originalDepositId);
        try {
            RefundRequestResource[] resources = Optional.ofNullable(
                    client.get()
                            .uri(uriBuilder ->
                                    uriBuilder
                                            .path("/refunds/originalDeposits")
                                            .queryParam("originalDepositIds", originalDepositId)
                                            .build()
                            )
                            .headers(httpHeaders -> {
                                        httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                                        //httpHeaders.add("status", "COMPLETE");
                                    }
                            )
                            .accept(MediaType.APPLICATION_JSON)
                            .retrieve()
                            .bodyToMono(RefundRequestResource[].class)
                            .block()
            ).orElse(new RefundRequestResource[]{});

            for (RefundRequestResource resource : resources) {
                log.info("\n[Payment Exceptions Query Rest Client] [getRefundsByOriginalDepositTransactionId] (Response): {}", resource);
            }

            return mapper.mapRefundRequestResourcesToDomainRefund(resources);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<List<RefundModel>> getRefundsAssociatedWithCurrentUser(TaskStatus status, Integer page, Integer pageSize) {
        /*
        get pending approvals where this user is the assignedTo user
        get rejections where this user is the assignedTo user
        get exceptions where this user is the assignedTo user
         */
        log.info("\n[Payment Exceptions Query Rest Client] [getRefundsAssociatedWithCurrentUser] (GET): status: {}, user: {}", status, authHandler.getCurrentUser());

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();


        Function<UriBuilder, URI> BuildUrl = (UriBuilder builder) -> {
            builder.path("/refunds/user/{userId}");

            if (status == TODO) {
                builder.queryParam("status", PENDING_APPROVAL.name(), REJECTED.name(), EXCEPTION.name());
            } else if (status == COMPLETED) {
                builder.queryParam("status", COMPLETE.name());
            }

            return builder.build(authHandler.getCurrentUserId());
        };

        try {
            ClientResponse response = client.get()
                    .uri(BuildUrl)
                    .headers(httpHeaders -> httpHeaders.putAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getRefundsAssociatedWithCurrentUser] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

            if (response != null) {
                RefundRequestResource[] resources = response
                        .bodyToMono(RefundRequestResource[].class)
                        .block();

                log.info("\n[Payment Exceptions Query Rest Client] [getRefundsAssociatedWithCurrentUser] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                APIResponseContainerModel<List<RefundModel>> searchResults = new APIResponseContainerModel<>();
                List<RefundModel> mappedSearchResults = mapper.mapRefundRequestResourcesToDomainRefund(resources);
                //log.info("\n[Payment Exceptions Query Rest Client] [getRefundsAssociatedWithCurrentUser] (Mapped Response): {}", mappedSearchResults);
                searchResults.setBody(mappedSearchResults);


                return searchResults;
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    } 

    @Override
    public APIResponseContainerModel<List<MisappliedPaymentRequestModel>> getMisappliedPaymentsAssociatedWithCurrentUser(TaskStatus status, Integer page, Integer pageSize) {
        log.info("\n[Payment Exceptions Query Rest Client] [getMisappliedPaymentsAssociatedWithCurrentUser] (GET): status: {}, user: {}", status, authHandler.getCurrentUser());

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        addIfPresent(headers, "page-number", page);
        addIfPresent(headers, "page-size", pageSize);

        Function<UriBuilder, URI> BuildUrl = (UriBuilder builder) -> {
            builder.path("/misapplied-payments/user/{userId}");

            if (status == TODO) {
                builder.queryParam("status", PENDING_APPROVAL.name());
            } else if (status == COMPLETED) {
                builder.queryParam("status", COMPLETE.name());
            }

            return builder.build(authHandler.getCurrentUserId());
        };

        try {
            ClientResponse response = client.get()
                    .uri(BuildUrl)
                    .headers(httpHeaders -> httpHeaders.putAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getMisappliedPaymentsAssociatedWithCurrentUser] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

            if (response != null) {
                MisappliedPaymentRequestResource[] resources = response
                        .bodyToMono(MisappliedPaymentRequestResource[].class)
                        .block();

                log.info("\n[Payment Exceptions Query Rest Client] [getMisappliedPaymentsAssociatedWithCurrentUser] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                APIResponseContainerModel<List<MisappliedPaymentRequestModel>> searchResults = new APIResponseContainerModel<>();
                List<MisappliedPaymentRequestModel> mappedSearchResults = Arrays.asList(resources).stream().map(mapper::mapMisappliedPaymentRequestResourceToDomain).collect(Collectors.toList());
                //log.info("\n[Payment Exceptions Query Rest Client] [getMisappliedPaymentsAssociatedWithCurrentUser] (Mapped Response): {}", mappedSearchResults);
                searchResults.setBody(mappedSearchResults);

                try {
                    if (page != null && pageSize != null) {
                        searchResults.setPage(Integer.parseInt(response.headers().header("page-number").get(0)));
                        searchResults.setPageSize(Integer.parseInt(response.headers().header("page-size").get(0)));
                        searchResults.setMaxPage(Integer.parseInt(response.headers().header("max-page").get(0)));
                        searchResults.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                        searchResults.setHasNextPage(Boolean.parseBoolean(response.headers().header("has-next-page").get(0)));
                        searchResults.setHasPrevPage(Boolean.parseBoolean(response.headers().header("has-prev-page").get(0)));
                    }
                } catch (Exception e) {
                    log.error("Failed to add pagination headers to misapplied payments tasks results!");
                }

                return searchResults;
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<List<MisappliedPaymentRequestModel>> getMisappliedPaymentsWithPendingApprovals(ApprovalStatus status, Integer page, Integer pageSize, List<String> divisions, boolean invert) {
        log.info("\n[Payment Exceptions Query Rest Client] [getMisappliedPaymentsWithPendingApprovals] (GET): {}", status);

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        addIfPresent(headers, "page-number", page);
        addIfPresent(headers, "page-size", pageSize);
        addIfPresent(headers, "divisions", divisions);
        addIfPresent(headers,"invert", invert);
        String path = "/misapplied-payments/approvals";

        Function<UriBuilder, URI> BuildUrl = (UriBuilder builder) -> {
            switch (status) {
                case APPROVED:
                    return builder
                            .path(path)
                            .queryParam("approved", true)
                            .build();
                case REJECTED:
                    return builder
                            .path(path)
                            .queryParam("rejected", true)
                            .build();
                case PENDING:
                    return builder
                            .path(path)
                            .queryParam("pending", true)
                            .build();
                case COMPLETED:
                    return builder
                            .path(path)
                            .queryParam("completed", true)
                            .build();
                case ALL:
                default:
                    return builder
                            .path(path)
                            .queryParam("approved", true)
                            .queryParam("pending", true)
                            .queryParam("rejected", true)
                            .queryParam("completed", true)
                            .build();
            }
        };

        try {
            ClientResponse response = client.get()
                    .uri(BuildUrl)
                    .headers(httpHeaders -> {
                                httpHeaders.addAll(headers);
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [getMisappliedPaymentsWithPendingApprovals] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    MisappliedPaymentRequestResource[] resources = StringToResource.convert(rawResponse, MisappliedPaymentRequestResource[].class);

                    log.info("\n[Payment Exceptions Query Rest Client] [getMisappliedPaymentsWithPendingApprovals] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                    APIResponseContainerModel<List<MisappliedPaymentRequestModel>> searchResults = new APIResponseContainerModel<>();
                    List<MisappliedPaymentRequestModel> mappedSearchResults = Arrays.asList(resources).stream().map(mapper::mapMisappliedPaymentRequestResourceToDomain).collect(Collectors.toList());
                    searchResults.setBody(mappedSearchResults);

                    try {
                        if (page != null && pageSize != null) {
                            searchResults.setPage(Integer.parseInt(response.headers().header("page-number").get(0)));
                            searchResults.setPageSize(Integer.parseInt(response.headers().header("page-size").get(0)));
                            searchResults.setMaxPage(Integer.parseInt(response.headers().header("max-page").get(0)));
                            searchResults.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                            searchResults.setHasNextPage(Boolean.parseBoolean(response.headers().header("has-next-page").get(0)));
                            searchResults.setHasPrevPage(Boolean.parseBoolean(response.headers().header("has-prev-page").get(0)));
                        }
                    } catch (Exception e) {
                        log.error("Failed to add pagination headers to misapplied-payment approvals results!");
                    }

                    return searchResults;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                    return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<List<RefundModel>> getRefundsWithExceptions(ExceptionStatus status, Integer page, Integer pageSize,
                                                                                 DivisionUtility.DivisionQueryDetails divisionQueryDetails) {
        log.info("\n[Payment Exceptions Query Rest Client] [getRefundsWithExceptions] (GET): status:{}", status);

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        addIfPresent(headers,"spc-division-numbers",String.join(",",divisionQueryDetails.divisions));
        addIfPresent(headers,"invert",divisionQueryDetails.invert);

        Function<UriBuilder, URI> BuildUrl = (UriBuilder builder) -> {
            builder = builder.path("/refunds/exceptions");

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

        try {
            ClientResponse response = client.get()
                    .uri(BuildUrl)
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getRefundsWithExceptions] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

            if (response != null) {
                RefundRequestResource[] resources = response
                        .bodyToMono(RefundRequestResource[].class)
                        .block();

                log.info("\n[Payment Exceptions Query Rest Client] [getRefundsWithExceptions] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                APIResponseContainerModel<List<RefundModel>> searchResults = new APIResponseContainerModel<>();
                List<RefundModel> mappedSearchResults = mapper.mapRefundRequestResourcesToDomainRefund(resources);
                log.info("\n[Payment Exceptions Query Rest Client] [getRefundsWithExceptions] (Mapped Response): {}", mappedSearchResults);
                searchResults.setBody(mappedSearchResults);


                return searchResults;
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<List<RefundModel>> getRefundsWithPendingApprovals(ApprovalStatus status, Integer page, Integer pageSize,
                                                                                       DivisionUtility.DivisionQueryDetails divisionQueryDetails) {
        log.info("\n[Payment Exceptions Query Rest Client] [getRefundsWithPendingApprovals] (GET): {}", status);

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        addIfPresent(headers,"spc-division-numbers",String.join(",",divisionQueryDetails.divisions));
        addIfPresent(headers,"invert",divisionQueryDetails.invert);

        Function<UriBuilder, URI> BuildUrl = (UriBuilder builder) -> {
            switch (status) {
                case APPROVED:
                    return builder
                            .path("/refunds/approvals")
                            .queryParam("approved", true)
                            .build();
                case REJECTED:
                    return builder
                            .path("/refunds/approvals")
                            .queryParam("rejected", true)
                            .build();
                case PENDING:
                    return builder
                            .path("/refunds/approvals")
                            .queryParam("pending", true)
                            .build();
                case COMPLETED:
                    return builder
                            .path("/refunds/approvals")
                            .queryParam("completed", true)
                            .build();
                case ALL:
                default:
                    return builder
                            .path("/refunds/approvals")
                            .queryParam("approved", true)
                            .queryParam("pending", true)
                            .queryParam("rejected", true)
                            .queryParam("completed", true)
                            .build();
            }
        };

        try {
            ClientResponse response = client.get()
                    .uri(BuildUrl)
                    .headers(httpHeaders -> {
                                httpHeaders.addAll(headers);
                            }
                    )
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [getRefundsWithPendingApprovals] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    RefundRequestResource[] resources = StringToResource.convert(rawResponse, RefundRequestResource[].class);

                    log.info("\n[Payment Exceptions Query Rest Client] [getRefundsWithPendingApprovals] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                    APIResponseContainerModel<List<RefundModel>> searchResults = new APIResponseContainerModel<>();
                    List<RefundModel> mappedSearchResults = mapper.mapRefundRequestResourcesToDomainRefund(resources);
                    //log.info("\n[Payment Exceptions Query Rest Client] [getRefundsWithPendingApprovals] (Mapped Response): {}", mappedSearchResults);
                    searchResults.setBody(mappedSearchResults);


                    return searchResults;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                    return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public CreditCardChargebackModel getChargeback(String chargebackId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getChargeback] (GET): chargebackId: {}", chargebackId);

        try {
            ChargebackRecordResource resource =
                    client.get()
                            .uri("/chargebacks/{chargebackId}", chargebackId)
                            .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                            .accept(MediaType.APPLICATION_JSON)
                            .retrieve()
                            .bodyToMono(ChargebackRecordResource.class)
                            .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getChargeback] (Response): {}", resource);

            return mapper.mapChargebackRecordResourceToDomain(resource);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    @RestClientOperation(httpMethod = HttpMethod.PATCH, endpoint = "/chargebacks", description = "Search for chargebacks (params={searchParams})\n\n(page={page}, pageSize={pageSize})")
    public APIResponseContainerModel<List<CreditCardChargebackModel>> retrieveChargebacks(ChargebackSearchParamsModel searchParams, Integer page, Integer pageSize) {
        /**
         *     TODO
         *      private String sortBy;
         *      private String sortDirection;
         */
        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        addIfPresent(headers, "billing-account-number", searchParams.getBillingAccountNumber());
        addIfPresent(headers, "spc-division-number", String.join(",",searchParams.getDivisionQueryDetails().divisions));
        addIfPresent(headers, "invert", searchParams.getDivisionQueryDetails().invert);
        addIfPresent(headers, "page-number", page);
        addIfPresent(headers, "page-size", pageSize);
        Function<UriBuilder, URI> BuildUrl = (UriBuilder builder) -> {
            builder.path("/chargebacks");

            addIfPresent(builder, "minDate",
                    Optional.ofNullable(searchParams.getDateRangeFrom()).map(ld -> ld.format(dtf)).orElse(null)
            );
            addIfPresent(builder, "maxDate",
                    Optional.ofNullable(searchParams.getDateRangeTo()).map(ld -> ld.format(dtf)).orElse(null)
            );

            addIfPresent(builder, "firstSix", searchParams.getCCFirst6());
            addIfPresent(builder, "lastFour", searchParams.getLast4());
            addIfPresent(builder, "sequenceNumber", searchParams.getSequenceNumber());

            addIfPresent(builder, "isInquiry", searchParams.isInquiry());
            addIfPresent(builder, "allocated", searchParams.getAllocated());
            addIfPresent(builder, "spsTransId", searchParams.getSpsTransId());
            addIfPresent(builder, "providerRefTransId", searchParams.getProviderRefTransId());

            if (searchParams.getStatus() == ChargebackStatus.RESPONSE_NEEDED) {
                builder.queryParam("status", ChargebackStatusResource.RECEIVED.name());
            }

            return builder.build();
        };

        log.info("[Payment Exceptions Query Rest Client] [retrieveChargebacks] (GET) params: {}, headers: {}", searchParams, headers);

        List<ChargebackRecordResource> returnedResources;
        try {
            ClientResponse response = client.get()
                    .uri(BuildUrl)
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [retrieveChargebacks] (Status Code): {}", response.statusCode());

                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [retrieveChargebacks] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    ChargebackRecordResource[] resources = StringToResource.convert(rawResponse, ChargebackRecordResource[].class);
                    returnedResources = Arrays.asList(resources);

                    try {
                        log.info("\n[Payment Exceptions Query Rest Client] [retrieveChargebacks] (Response): Page: {} (size: {}), Count: {}, IDs: {}",
                                page,
                                pageSize,
                                returnedResources.size(),
                                returnedResources.stream().map(ChargebackRecordResource::getChargebackId).toArray()
                        );
                    } catch (Exception e) {
                        log.error("Error reading response from Payment Exceptions Query: {}", resources);
                    }

                    APIResponseContainerModel<List<CreditCardChargebackModel>> chargebackResults = new APIResponseContainerModel<>();
                    List<CreditCardChargebackModel> mappedChargebackResults = mapper.mapChargebackRecordResourcesToModels(resources);
                    log.info("\n[Payment Exceptions Query Rest Client] [retrieveChargebacks] (Mapped Response): {}", mappedChargebackResults);
                    chargebackResults.setBody(mappedChargebackResults);

                    try {
                        if (page != null && pageSize != null) {
                            chargebackResults.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                        }
                    } catch (Exception e) {
                        log.error("Failed to add pagination headers to chargebacks results!");
                    }

                    return chargebackResults;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public long getUnallocatedChargebacksCount(DivisionUtility.DivisionQueryDetails divisionQueryDetails) {
        log.info("[Payment Exceptions Query Rest Client] [getUnallocatedCount] (GET) no params");

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
        addIfPresent(headers, "spc-division-number", String.join(",",divisionQueryDetails.divisions));
        addIfPresent(headers, "invert", divisionQueryDetails.invert);

        try {
            ClientResponse response = client.get()
                    .uri("/chargebacks/unallocated/count")
                    .headers(httpHeaders -> httpHeaders.putAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [getUnallocatedCount] (Status Code): {}", response.statusCode());
                //log.info("\n[Payment Exceptions Query Rest Client] [getUnallocatedCount] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

                return Optional.ofNullable(response.bodyToMono(long.class).block()).orElse(0L);
            } else {
                return 0L;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public int getReturnFeeAmount(String stateCode) {
        log.info("[Payment Exceptions Query Rest Client] [getReturnFeeAmount] (GET) no params");

        try {
            ClientResponse response = client.get()
                    .uri("/returns/fee-amount-by-state/{stateCode}", stateCode.toUpperCase())
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [getReturnFeeAmount] (Status Code): {}", response.statusCode());
                //log.info("\n[Payment Exceptions Query Rest Client] [getUnallocatedCount] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

                String rawResponse = response.bodyToMono(String.class).block();
                Integer obj = StringToResource.convert(rawResponse, Integer.class);
                return Optional.ofNullable(obj).orElse(0);
            } else {
                return 0;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<List<RefundFileUploadRecordModel>> getRefundUploadHistory(Integer page, Integer pageSize) {
        log.info("\n[Payment Exceptions Query Rest Client] [getRefundUploadHistory] (GET)");

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();


        List<RefundFileSummaryResource> returnedResources;
        try {
            ClientResponse response = client.get()
                    .uri("/refunds/files")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();


            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [getRefundUploadHistory] (Status Code): {}", response.statusCode());

                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [getRefundUploadHistory] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    RefundFileSummaryResource[] resources = StringToResource.convert(rawResponse, RefundFileSummaryResource[].class);
                    returnedResources = Arrays.asList(resources);

                    try {
                        log.info("\n[Payment Exceptions Query Rest Client] [getRefundUploadHistory] (Response): Page: {} (size: {}), Count: {}, IDs: {}",
                                page,
                                pageSize,
                                returnedResources.size(),
                                returnedResources.stream().map(RefundFileSummaryResource::getRefundFileId).toArray()
                        );
                    } catch (Exception e) {
                        log.error("Error reading response from Payment Exceptions Query: {}", resources);
                    }

                    APIResponseContainerModel<List<RefundFileUploadRecordModel>> refundFileResults = new APIResponseContainerModel<>();
                    List<RefundFileUploadRecordModel> mappedRefundResults = mapper.mapRefundFileSummaryResourcesToDomain(resources);
                    log.info("\n[Payment Exceptions Query Rest Client] [getRefundUploadHistory] (Mapped Response): {}", mappedRefundResults);
                    refundFileResults.setBody(mappedRefundResults);



                    return refundFileResults;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.info("\n[Payment Exceptions Query Rest Client] [getRefundUploadHistory] (ERROR): Response was null");
                return null;
            }
        } catch(WebClientResponseException e){
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<List<CreditCardChargebackFileUploadRecordModel>> getChargebackUploadHistory(Integer page, Integer pageSize) {
        log.info("\n[Payment Exceptions Query Rest Client] [getChargebackUploadHistory] (GET)");

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();


        List<ChargebackFileSummaryResource> returnedResources;
        try {
            ClientResponse response = client.get()
                    .uri("/chargebacks/files")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();


            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [getChargebackUploadHistory] (Status Code): {}", response.statusCode());

                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [getChargebackUploadHistory] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    ChargebackFileSummaryResource[] resources = StringToResource.convert(rawResponse, ChargebackFileSummaryResource[].class);
                    returnedResources = Arrays.asList(resources);

                    try {
                        log.info("\n[Payment Exceptions Query Rest Client] [getChargebackUploadHistory] (Response): Page: {} (size: {}), Count: {}, IDs: {}",
                                page,
                                pageSize,
                                returnedResources.size(),
                                returnedResources.stream().map(ChargebackFileSummaryResource::getChargebackFileId).toArray()
                        );
                    } catch (Exception e) {
                        log.error("Error reading response from Payment Exceptions Query: {}", resources);
                    }

                    APIResponseContainerModel<List<CreditCardChargebackFileUploadRecordModel>> chargebackFileResults = new APIResponseContainerModel<>();
                    List<CreditCardChargebackFileUploadRecordModel> mappedChargebackResults = mapper.mapChargebackFileSummaryResourcesToDomain(resources);
                    log.info("\n[Payment Exceptions Query Rest Client] [getChargebackUploadHistory] (Mapped Response): {}", mappedChargebackResults);
                    chargebackFileResults.setBody(mappedChargebackResults);

                    try {
                        if (page != null && pageSize != null) {
                            chargebackFileResults.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                        }
                    } catch (Exception e) {
                        log.error("Failed to add pagination headers to chargebacks files results! ex: " + e.getMessage());
                    }

                    return chargebackFileResults;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.info("\n[Payment Exceptions Query Rest Client] [getChargebackUploadHistory] (ERROR): Response was null");
                return null;
            }
        } catch(WebClientResponseException e){
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<UploadParseError> getReturnParseErrors(String returnFileId){
        log.info("\n[Payment Exceptions Query Rest Client] [getReturnParseErrors] (GET): returnFileId: {}", returnFileId);

        try {
            ClientResponse response = client.get()
                    .uri("/returns/errors/{returnFileId}", returnFileId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getReturnParseErrors] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

            if (response != null){
                FailedReturnCreationResource[] resources = response
                        .bodyToMono(FailedReturnCreationResource[].class)
                        .block();

                log.info("\n[Payment Exceptions Query Rest Client] [getReturnParseErrors] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                return mapper.mapFailedReturnCreationResourcesToReturnParseErrorModels(resources);
            }
            else {
                return null;
            }
        }
        catch(WebClientResponseException e){
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<UploadParseError> getChargebackParseErrors(String chargebackFileId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getChargebackParseErrors] (GET): chargebackFileId: {}", chargebackFileId);

        try {
            ClientResponse response = client.get()
                    .uri("/chargebacks/errors/{charegabckFileId}", chargebackFileId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getChargebackParseErrors] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

            if (response != null) {
                FailedChargebackCreationResource[] resources = response
                        .bodyToMono(FailedChargebackCreationResource[].class)
                        .block();

                log.info("\n[Payment Exceptions Query Rest Client] [getChargebackParseErrors] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                return mapper.mapFailedChargebackCreationResourcesToChargebackParseErrorModels(resources);
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<CreditCardChargebackModel> getChargebacksByChargebackFileId(String chargebackFileId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getChargebacksByChargebackFileId] (GET): chargebackFileId: {}", chargebackFileId);

        try {
            ClientResponse response = client.get()
                    .uri("/chargebacks/processed?chargebackFileId={chargebackFileId}", chargebackFileId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [getChargebacksByChargebackFileId] (Status Code): {}", response.statusCode());

                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [getChargebacksByChargebackFileId] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    ChargebackRecordResource[] resources = StringToResource.convert(rawResponse, ChargebackRecordResource[].class);

                    log.info("\n[Payment Exceptions Query Rest Client] [getChargebacksByChargebackFileId] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                    return mapper.mapChargebackRecordResourcesToModels(resources);
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.info("\n[Payment Exceptions Query Rest Client] [getChargebacksByChargebackFileId] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<PaymentExceptionModel> getPaymentExceptionsByChargebackFileId(String chargebackFileId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getPaymentExceptionsByChargebackFileId] (GET): chargebackFileId: {}", chargebackFileId);

        try {
            ClientResponse response = client.get()
                    .uri("/chargebacks/processed?chargebackFileId={chargebackFileId}", chargebackFileId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [getPaymentExceptionsByChargebackFileId] (Status Code): {}", response.statusCode());

                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [getPaymentExceptionsByChargebackFileId] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    PaymentExceptionResource[] resources = StringToResource.convert(rawResponse, PaymentExceptionResource[].class);

                    log.info("\n[Payment Exceptions Query Rest Client] [getPaymentExceptionsByChargebackFileId] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                    List<PaymentExceptionModel> pems = mapper.mapPaymentExceptionResourcesToModels(resources);
                    return pems;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.info("\n[Payment Exceptions Query Rest Client] [getPaymentExceptionsByChargebackFileId] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public RefundModel getRefund(String refundRequestId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getRefund] (GET): refundRequestId: {}", refundRequestId);

        try {
            ClientResponse response = client.get()
                    .uri("/refunds/{refundRequestId}", refundRequestId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [getRefund] (Status Code): {}", response.statusCode());

                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [getRefund] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    RefundRequestResource resource = StringToResource.convert(rawResponse, RefundRequestResource.class);

                    return mapper.mapRefundRequestResourceToDomainRefund(resource);
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.info("\n[Payment Exceptions Query Rest Client] [getRefund] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<UploadParseError> getRefundParseErrors(String refundFileId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getRefundParseErrors] (GET): refundFileId: {}", refundFileId);

        try {
            ClientResponse response = client.get()
                    .uri("/refunds/errors/{refundFileId}", refundFileId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getRefundParseErrors] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

            if (response != null) {
                FailedRefundCreationResource[] resources = response
                        .bodyToMono(FailedRefundCreationResource[].class)
                        .block();

                log.info("\n[Payment Exceptions Query Rest Client] [getRefundParseErrors] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                return mapper.mapFailedRefundCreationResourcesToUploadParseErrorModels(resources);
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    public UnprocessedRecordsFileModel getUnprocessedChargebackRecordsFile(String chargebackFileId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getUnprocessedChargebackRecordsFile] (GET): chargebackFileId: {}", chargebackFileId);

        try {
            ClientResponse response = client.get()
                    .uri("/chargebacks/unprocessed/{chargebackFileId}", chargebackFileId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getUnprocessedChargebackRecordsFile] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

            if (response != null) {
                String[] resources = response
                        .bodyToMono(String[].class)
                        .block();

                log.info("\n[Payment Exceptions Query Rest Client] [getUnprocessedChargebackRecordsFile] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                UnprocessedRecordsFileModel UnprocessedRecordsFileModel = new UnprocessedRecordsFileModel();
                UnprocessedRecordsFileModel.setData(resources);

                String filename = response.headers().header("chargeback-filename").get(0);

                UnprocessedRecordsFileModel.setFilename(filename);

                return UnprocessedRecordsFileModel;
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    public UnprocessedRecordsFileModel getUnprocessedRefundFile(String refundFileId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getUnprocessedRefundFile] (GET): refundFileId: {}", refundFileId);

        try {
            ClientResponse response = client.get()
                    .uri("/refunds/unprocessed/{refundFileId}", refundFileId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getUnprocessedRefundFile] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

            if (response != null) {
                String[] resources = response
                        .bodyToMono(String[].class)
                        .block();

                log.info("\n[Payment Exceptions Query Rest Client] [getUnprocessedRefundFile] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                UnprocessedRecordsFileModel UnprocessedRecordsFileModel = new UnprocessedRecordsFileModel();
                UnprocessedRecordsFileModel.setData(resources);

                String filename = response.headers().header("refund-filename").get(0);

                UnprocessedRecordsFileModel.setFilename(filename);

                return UnprocessedRecordsFileModel;
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    public UnprocessedRecordsFileModel getUnprocessedReturnRecordsFile(String returnFileId) {
        log.info("\n[Payment Exceptions Query Rest Client] [getUnprocessedReturnRecordsFile] (GET): returnFileId: {}", returnFileId);

        try {
            ClientResponse response = client.get()
                    .uri("/returns/unprocessed/{returnFileId}", returnFileId)
                    .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            log.info("\n[Payment Exceptions Query Rest Client] [getUnprocessedReturnRecordsFile] (Raw Response): {}", response != null ? response.toEntity(String.class) : "(null)");

            if (response != null) {
                String[] resources = response
                        .bodyToMono(String[].class)
                        .block();

                log.info("\n[Payment Exceptions Query Rest Client] [getUnprocessedReturnRecordsFile] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                UnprocessedRecordsFileModel UnprocessedRecordsFileModel = new UnprocessedRecordsFileModel();
                UnprocessedRecordsFileModel.setData(resources);

                String filename = response.headers().header("return-filename").get(0);

                UnprocessedRecordsFileModel.setFilename(filename);

                return UnprocessedRecordsFileModel;
            } else {
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<List<ElectronicFundsTransferReturnModel>> retrieveReturns(ReturnSearchParamsModel searchParams) {
        /**
         *     TODO
         *      private String sortBy;
         *      private String sortDirection;
         */
        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        addIfPresent(headers, "billing-account-number", searchParams.getBillingAccountNumber());
        if(!isEmpty(searchParams.getDivisionQueryDetails())) {
            addIfPresent(headers, "spc-division-number", String.join(",",searchParams.getDivisionQueryDetails().divisions));
            addIfPresent(headers, "invert", searchParams.getDivisionQueryDetails().invert);
        }


        Function<UriBuilder, URI> BuildUrl = (UriBuilder builder) -> {
            builder.path("/returns");

            addIfPresent(builder, "minDateCreated",
                    Optional.ofNullable(searchParams.getDateRangeFromCreated()).map(ld -> ld.format(dtf)).orElse(null)
            );
            addIfPresent(builder, "maxDateCreated",
                    Optional.ofNullable(searchParams.getDateRangeToCreated()).map(ld -> ld.format(dtf)).orElse(null)
            );

            AmountComparator amountComparator = searchParams.getAmountComparator();
            boolean amountsDefined = amountComparator != null && searchParams.getAmount() != null;
            if (amountsDefined) {
                if (amountComparator == AmountComparator.EQUALS) {
                    addIfPresent(builder, "amount", searchParams.getAmount());
                } else if (amountComparator == AmountComparator.GREATER_THAN) {
                    addIfPresent(builder, "minAmount", searchParams.getAmount());
                } else if (amountComparator == AmountComparator.LESS_THAN) {
                    addIfPresent(builder, "maxAmount", searchParams.getAmount());
                } else if (amountComparator == AmountComparator.BETWEEN) {
                    addIfPresent(builder, "minAmount", searchParams.getAmount());
                    addIfPresent(builder, "maxAmount", searchParams.getAmountRangeTo());
                }
            }

            addIfPresent(builder, "lastFour", searchParams.getLast4());
            addIfPresent(builder, "spsTransId", searchParams.getSpsTransId());

            for (ReturnStatus status : searchParams.getStatus()) {
                addIfPresent(builder, "status", status);
            }

            addIfPresent(builder, "reason", searchParams.getReason());

            return builder.build();
        };


        log.info("[Payment Exceptions Query Rest Client] [retrieveReturns] (GET) params: {}, headers: {}", searchParams, headers);

        List<ElectronicFundsTransferReturnModel> returnResources;
        try {
            ClientResponse response = client.get()
                    .uri(BuildUrl)
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [retrieveReturns] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [retrieveReturns] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    ReturnRecordResource[] resource = StringToResource.convert(rawResponse, ReturnRecordResource[].class);

                    log.info("\n[Payment Exceptions Query Rest Client] [retrieveReturns] (Response): {}", resource != null ? resource : "(null)");

                    returnResources = mapper.mapReturnRecordResourcesToDomain(resource);
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }

                APIResponseContainerModel<List<ElectronicFundsTransferReturnModel>> returnResults = new APIResponseContainerModel<>();
                returnResults.setBody(returnResources);

                return returnResults;
            } else {
            log.error("\n[Payment Exceptions Query Rest Client] [updateRefundRequest] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<List<ElectronicFundsTransferReturnModel>> getReturnsWithExceptions(SearchReturnExceptionModel searchParam, Integer page, Integer pageSize) {
        log.info("[Payment Exceptions Query Rest Client] [getReturnsWithExceptions] (GET) status: {}, page: {}", searchParam.getStatus(), page);
        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
        Function<UriBuilder, URI> BuildUrl = (UriBuilder builder) -> {
            builder = builder.path("/returns/exceptions");

            boolean resolvedState;
            if (searchParam.getStatus() == ExceptionStatus.UNHANDLED) {
                resolvedState = false;
            } else if (searchParam.getStatus() == ExceptionStatus.HANDLED) {
                resolvedState = true;
            } else {
                return builder.build(); // Default to all
            }
            return builder.queryParam("resolved", resolvedState).build();
        };

        addIfPresent(headers,"spc-division-number", String.join(",",searchParam.getDivisionQueryDetails().divisions));
        addIfPresent(headers, "invert", searchParam.getDivisionQueryDetails().invert);

        try {
            ClientResponse response = client.get()
                    .uri(BuildUrl)
                    .headers(httpHeaders -> httpHeaders.putAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [getReturnsWithExceptions] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [getReturnsWithExceptions] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    ReturnRecordResource[] resource = StringToResource.convert(rawResponse, ReturnRecordResource[].class);

                    log.info("\n[Payment Exceptions Query Rest Client] [getReturnsWithExceptions] (Response): {}", resource != null ? resource : "(null)");

                    List<ElectronicFundsTransferReturnModel> returnResources = mapper.mapReturnRecordResourcesToDomain(resource);

                    APIResponseContainerModel<List<ElectronicFundsTransferReturnModel>> returnResults = new APIResponseContainerModel<>();
                    returnResults.setBody(returnResources);

                    try {
                        if (page != null & pageSize != null) {
                            returnResults.setPage(Integer.parseInt(response.headers().header("page-number").get(0)));
                            returnResults.setPageSize(Integer.parseInt(response.headers().header("page-size").get(0)));
                            returnResults.setMaxPage(Integer.parseInt(response.headers().header("max-page").get(0)));
                            returnResults.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                            returnResults.setHasNextPage(Boolean.parseBoolean(response.headers().header("has-next-page").get(0)));
                            returnResults.setHasPrevPage(Boolean.parseBoolean(response.headers().header("has-prev-page").get(0)));
                        }
                    } catch (Exception e) {
                        log.error("Failed to add pagination headers to returns exceptions results!");
                    }

                    return returnResults;
                } else {
                    throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
                }
            } else {
                log.error("\n[Payment Exceptions Query Rest Client] [getReturnsWithExceptions] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<List<ReturnFileUploadRecordModel>> getReturnUploadHistory() {
        log.info("\n[Payment Exceptions Query Rest Client] [getReturnUploadHistory] (GET)");

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        try {
            ClientResponse response = client.get()
                    .uri("/returns/files")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Payment Exceptions Query Rest Client] [getReturnUploadHistory] (Status Code): {}", response.statusCode());
                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Payment Exceptions Query Rest Client] [getReturnUploadHistory] (Raw Response): {}", rawResponse);

                ReturnFileSummaryResource[] resources = StringToResource.convert(rawResponse, ReturnFileSummaryResource[].class);

                log.info("\n[Payment Exceptions Query Rest Client] [getReturnUploadHistory] (Response): COUNT: {}", resources != null ? resources.length : "(null)");

                List<ReturnFileUploadRecordModel> files = mapper.mapReturnFileSummaryResourcesToDomain(resources);

                APIResponseContainerModel<List<ReturnFileUploadRecordModel>> fileResults = new APIResponseContainerModel<>();
                fileResults.setBody(files);

                try {
                    fileResults.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                } catch (Exception e) {
                    log.error("Failed to add pagination headers to returns files results!");
                }

                return fileResults;
            } else {
                log.info("\n[Payment Exceptions Query Rest Client] [getReturnUploadHistory] (ERROR): Response was null");
                return null;
            }
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    public Map<String, EFTReturnReasonCodeModel> getAllReturnReasons() {
        ReturnReasonCodeSetResource resource;
        try {
            resource = client.get()
                .uri("/returns/reason-codes")
                .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .bodyToMono(ReturnReasonCodeSetResource.class)
                .block();
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }

        Map<String, EFTReturnReasonCodeModel> reasons = new HashMap<>();
        if (resource != null && !isEmpty(resource.getReasonCodes())) {
            resource.getReasonCodes().forEach((code, detail) -> reasons.put(code, mapper.mapReturnReasonCodeResourceToDomain(detail)));
        }

        return reasons;
    }

    private void addIfPresent(HttpHeaders headers, String header, Object value) {
        if (isEmpty(value)) return;
        headers.add(header, value.toString());
        log.info("\n[HEADER]: {} ==> {}", header, value.toString());
    }

    private void addIfPresent(UriBuilder builder, String param, Object value) {
        if (isEmpty(value)) return;
        builder.queryParam(param, value.toString());
        log.info("\n[QUERY PARAM]: {} ==> {}", param, value.toString());
    }
}
