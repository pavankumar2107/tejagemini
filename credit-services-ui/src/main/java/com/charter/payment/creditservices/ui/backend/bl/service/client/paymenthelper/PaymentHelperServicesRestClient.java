package com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper;

import com.charter.payment.bl.common.rest.PaymentRestClientHelper;
import com.charter.payment.bl.common.rest.PaymentRestErrorHelper;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.mapper.PaymentHelperServicesMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.resource.AccountSearchResultResource;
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

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * CreditsQueryServicesRestClient
 */

@Slf4j
@Component
public class PaymentHelperServicesRestClient implements PaymentHelperServices {
    private final WebClient client;
    private final String resourceName = "payment-helper-api";
    private final CreditServicesAuthenticationHandler authHandler;
    private final PaymentHelperServicesMapper mapper;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-M-d");

    @Autowired
    public PaymentHelperServicesRestClient(WebClient.Builder builder,
                                           CreditServicesUIBackendProperties properties,
                                           CreditServicesAuthenticationHandler authHandler,
                                           PaymentHelperServicesMapper mapper)
    {
        this.client = builder.baseUrl(properties.getPaymentHelperApiUrl()).build();
        this.authHandler = authHandler;
        this.mapper = mapper;
    }

    @Override
    public List<String> getActiveDivisionIds() {
        // account/v1/division/active
        log.info("[Payment Helper Rest Client] [getActiveDivisionIds] (GET)");

        try {
            String[] response =
                    client.get()
                            .uri("/division/active")
                            .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                            .accept(MediaType.APPLICATION_JSON)
                            .retrieve()
                            .bodyToMono(String[].class)
                            .block();


            log.info("[Payment Helper Rest Client] [getActiveDivisionIds] (Response): {}", (Object)response);

            if (response == null) {
                return new ArrayList<>();
            }

            return Arrays.asList(response);
        } catch (WebClientResponseException e) {
            log.error("Unable to retrieve active division list", PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName));
            return Collections.emptyList();
        }
    }

    @Override
    public List<String> getRestrictedDivisionIds() {
        log.info("[Payment Helper Rest Client] [getRestrictedDivisionIds] (GET)");

        try {
            String[] response =
                    client.get()
                            .uri("/division/restricted")
                            .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                            .accept(MediaType.APPLICATION_JSON)
                            .retrieve()
                            .bodyToMono(String[].class)
                            .block();


            log.info("[Payment Helper Rest Client] [getRestrictedDivisionIds] (Response): {}", (Object)response);

            if (response == null) {
                return new ArrayList<>();
            }

            return Arrays.asList(response);
        } catch (WebClientResponseException e) {
            log.error("Unable to retrieve restricted division list", PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName));
            return Collections.emptyList();
        }
    }

    @Override
    public boolean checkAccountExists(CustomerIdentityModel customerIdentity) {
        log.info("[Payment Helper Rest Client] [checkAccountExists] (GET): customerIdentity: {}", customerIdentity);

        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
        addIfPresent(headers, "biller-account-number", customerIdentity.getBillingAccountNumber());
        addIfPresent(headers, "spc-division-number", customerIdentity.getSpectrumCoreDivisionId());
        addIfPresent(headers, "solo-account-id", customerIdentity.getSoloAccountNumber());

        try {
            ClientResponse response =
                    client.get()
                            .uri("/account")
                            .headers(httpHeaders -> httpHeaders.addAll(headers))
                            .accept(MediaType.APPLICATION_JSON)
                            .exchange()
                            .block();


            log.info("[Payment Helper Rest Client] [checkAccountExists] (Response): {}", response);

            if (response == null) {
                return false;
            }

            return response.statusCode().is2xxSuccessful();
        } catch (WebClientResponseException e) {
            throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
        }
    }

    @Override
    public List<AccountModel> retrieveAccountInformation(CustomerIdentityModel customerIdentity) {
        log.info("[Payment Helper Rest Client] [retrieveAccountInformation] (GET): customerIdentity: {}", customerIdentity);

        List<AccountModel> accountModels;

            try {
                HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
                addIfPresent(headers, "biller-account-number", customerIdentity.getBillingAccountNumber());
                addIfPresent(headers, "spc-division-number", customerIdentity.getSpectrumCoreDivisionId());
                addIfPresent(headers, "solo-account-id", customerIdentity.getSoloAccountNumber());
                addIfPresent(headers, "skip-validate-check", true);
                AccountSearchResultResource resource = new AccountSearchResultResource();
                try {
                    resource =
                            client.get()
                                    .uri("/account-division")
                                    .headers(httpHeaders -> httpHeaders.addAll(headers))
                                    .accept(MediaType.APPLICATION_JSON)
                                    .retrieve()
                                    .bodyToMono(AccountSearchResultResource.class)
                                    .block();
                } catch (Exception ex) {
                    // suppress
                    log.error("Error retrieving account information: {}", ex);
                }

                log.info("[Payment Helper Rest Client] [retrieveAccountInformation] (Response): {}", resource);

                accountModels = mapper.mapAccountSearchResultResourceToModel(resource).stream()
                        .peek(model -> model.setCustomerName("unknown") )
                        .collect(Collectors.toList());
            } catch (WebClientResponseException e) {
                throw PaymentRestErrorHelper.handleWebClientResponseException(e, resourceName);
            }

        return accountModels;
    }

    private void addIfPresent(HttpHeaders headers, String header, Object value) {
        if (isEmpty(value)) return;
        headers.add(header, value.toString());
        log.info("[HEADER]: {} ==> {}", header, value.toString());
    }

    private void addIfPresent(UriBuilder builder, String param, Object value) {
        if (isEmpty(value)) return;
        builder.queryParam(param, value.toString());
        log.info("[QUERY PARAM]: {} ==> {}", param, value.toString());
    }
}
