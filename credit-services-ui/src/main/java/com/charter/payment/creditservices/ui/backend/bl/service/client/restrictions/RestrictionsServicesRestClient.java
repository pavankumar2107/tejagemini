package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions;

import com.charter.payment.bl.common.rest.PaymentRestClientHelper;
import com.charter.payment.bl.common.rest.PaymentRestErrorHelper;
import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.logging.StringToResource;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesRestErrorHelper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.mapper.RestrictionsServicesMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources.PaymentRestrictionResource;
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

import java.time.format.DateTimeFormatter;
import java.util.*;
import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * CreditsQueryServicesRestClient
 */

@Slf4j
@Component
public class RestrictionsServicesRestClient implements RestrictionsServices {
    private final WebClient client;
    private final String resourceName = "restrictions-api";
    private final RestrictionsServicesMapper mapper;
    private final CreditServicesAuthenticationHandler authHandler;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServices;

    @Autowired
    public RestrictionsServicesRestClient(WebClient.Builder builder, CreditServicesUIBackendProperties properties,
                                          RestrictionsServicesMapper mapper, CreditServicesAuthenticationHandler authHandler,
                                          ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServices)
    {
        this.mapper = mapper;
        this.client = builder.baseUrl(properties.getRestrictionsApiUrl()).build();
        this.authHandler = authHandler;
        this.serviceConfigPropertyHelperServices = serviceConfigPropertyHelperServices;
    }

    @Override
    public RestrictionModel getRestriction(String restrictionId) {
        log.info("\n[Restriction Rest Client] [retrieveRestriction] (GET): restrictionId: {}", restrictionId);

        try {
            PaymentRestrictionResource resource =
                    client.get()
                            .uri("/restrictions/{restrictionId}", restrictionId)
                            .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                            .accept(MediaType.APPLICATION_JSON)
                            .retrieve()
                            .bodyToMono(PaymentRestrictionResource.class)
                            .block();

            log.info("\n[Restriction Rest Client] [retrieveRestriction] (Response): {}", resource);

            return mapper.mapPaymentRestrictionResourceToModel(resource);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public APIResponseContainerModel<SearchReturnModel<RestrictionModel>> retrieveRestrictions(RestrictionSearchParamsModel searchParams) {
        /**
         *     TODO
         *      private String sortBy;
         *      private String sortDirection;
         */
        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
        Integer pageSize = Integer.valueOf(serviceConfigPropertyHelperServices.getPropertyValueWithPropertyName("query.research.maxRows"));

        addIfPresent(headers, "page-number", 1);
        addIfPresent(headers, "page-size", pageSize);

        addIfPresent(headers, "billing-account-number", searchParams.getBillingAccountNumber());
        addIfPresent(headers, "spc-division-numbers", searchParams.getDivisions());
        addIfPresent(headers, "invert", searchParams.getInvert());

        addIfPresent(headers, "minDate",
                Optional.ofNullable(searchParams.getDateRangeFrom()).map(ld -> ld.format(dtf)).orElse(null)
        );
        addIfPresent(headers, "maxDate",
                Optional.ofNullable(searchParams.getDateRangeTo()).map(ld -> ld.format(dtf)).orElse(null)
        );

        addIfPresent(headers, "activeOnly", searchParams.getActive());

        if (searchParams.getType() != PaymentMethodType.ALL) {
            addIfPresent(headers, "type", searchParams.getType());
        }
        if (searchParams.getRestrictionReasons().size() > 0 && searchParams.getRestrictionReasons().get(0) != RestrictionReason.ALL) {
            addIfPresent(headers, "reason", searchParams.getRestrictionReasons().get(0));
        }

        log.info("[Restriction Rest Client] [retrieveRestrictions] (GET) params: {}, headers: {}", searchParams, headers);

        List<PaymentRestrictionResource> returnedResources;
        try {
            ClientResponse response = client.get()
                    .uri("/restrictions")
                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                    .accept(MediaType.APPLICATION_JSON)
                    .exchange()
                    .block();

            if (response != null) {
                log.info("\n[Restriction Rest Client] [retrieveRestrictions] (Status Code): {}", response.statusCode());

                String rawResponse = response.bodyToMono(String.class).block();
                log.info("\n[Restriction Rest Client] [retrieveRestrictions] (Raw Response): {}", rawResponse);

                if (response.statusCode().is2xxSuccessful()) {
                    PaymentRestrictionResource[] resources = StringToResource.convert(rawResponse, PaymentRestrictionResource[].class);
                    returnedResources = Arrays.asList(resources);

                    try {
                        log.info("\n[Restriction Rest Client] [retrieveRestrictions] (Response): Page: {} (size: {}), Count: {}, IDs: {}",
                                1,
                                pageSize,
                                returnedResources.size(),
                                returnedResources.stream().map(PaymentRestrictionResource::getId).toArray()
                        );
                    } catch (Exception e) {
                        log.error("Error reading response from Payment Exceptions Query: {}", resources);
                    }

                    List<RestrictionModel> mappedRestrictionResults = mapper.mapPaymentRestrictionResourcesToModels(resources);
                    log.info("\n[Restriction Rest Client] [retrieveRestrictions] (Mapped Response): {}", mappedRestrictionResults);

                    boolean moreRecordsAreAvailable = false;
                    if( mappedRestrictionResults.size() == pageSize ) {
                        moreRecordsAreAvailable = true;
                        mappedRestrictionResults.remove(pageSize - 1);
                    }

                    APIResponseContainerModel<SearchReturnModel<RestrictionModel>> restrictionSearchReturnModel = new APIResponseContainerModel<>();
                    restrictionSearchReturnModel.setBody(new SearchReturnModel<>());
                    restrictionSearchReturnModel.getBody().setRecords(mappedRestrictionResults);
                    restrictionSearchReturnModel.getBody().setMoreRecordsAreAvailable(moreRecordsAreAvailable);

                    try {
                        restrictionSearchReturnModel.setPage(Integer.parseInt(response.headers().header("page-number").get(0)));
                        restrictionSearchReturnModel.setPageSize(Integer.parseInt(response.headers().header("page-size").get(0)));
                        restrictionSearchReturnModel.setMaxPage(Integer.parseInt(response.headers().header("max-page").get(0)));
                        restrictionSearchReturnModel.setTotalResults(Integer.parseInt(response.headers().header("total-results").get(0)));
                        restrictionSearchReturnModel.setHasNextPage(Boolean.parseBoolean(response.headers().header("has-next-page").get(0)));
                        restrictionSearchReturnModel.setHasPrevPage(Boolean.parseBoolean(response.headers().header("has-prev-page").get(0)));
                    } catch (Exception e) {
                        log.error("Failed to add pagination headers to restrictions results!");
                    }

                    return restrictionSearchReturnModel;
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
    public RestrictionModel createRestriction(RestrictionRequestModel restrictionRequest) {
        log.info("\n[Restriction Rest Client] [createRestriction] (POST)");

        restrictionRequest.setUser(mapper.mapUserDomainToUserResource(authHandler.getCurrentUser()));

        try {
            PaymentRestrictionResource resource =
                    client.post()
                            .uri("/restrictions")
                            .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                            .accept(MediaType.APPLICATION_JSON)
                            .bodyValue(restrictionRequest)
                            .retrieve()
                            .bodyToMono(PaymentRestrictionResource.class)
                            .block();

            log.info("\n[Restriction Rest Client] [createRestriction] (Response): {}", resource);

            return mapper.mapPaymentRestrictionResourceToModel(resource);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public RestrictionModel updateRestriction(String restrictionId, RestrictionRequestModel restrictionUpdate) {
        log.info("\n[Restriction Rest Client] [updateRestriction] (GET): restrictionId: {}", restrictionId);

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();

        addIfPresent(headers, "solo-account-id", restrictionUpdate.getPaymentRestriction().getCustomerIdentity().getSoloAccountNumber());
        addIfPresent(headers, "spc-division-number", restrictionUpdate.getPaymentRestriction().getCustomerIdentity().getSpectrumCoreDivisionId());
        addIfPresent(headers, "billing-account-number", restrictionUpdate.getPaymentRestriction().getCustomerIdentity().getBillingAccountNumber());

        restrictionUpdate.setUser(mapper.mapUserDomainToUserResource(authHandler.getCurrentUser()));

        try {
            PaymentRestrictionResource resource =
                    client.patch()
                            .uri("/restrictions/{restrictionId}", restrictionId)
                            .headers(httpHeaders -> httpHeaders.addAll(headers))
                            .accept(MediaType.APPLICATION_JSON)
                            .bodyValue(restrictionUpdate)
                            .retrieve()
                            .bodyToMono(PaymentRestrictionResource.class)
                            .block();

            log.info("\n[Restriction Rest Client] [updateRestriction] (Response): {}", resource);

            return mapper.mapPaymentRestrictionResourceToModel(resource);
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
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
