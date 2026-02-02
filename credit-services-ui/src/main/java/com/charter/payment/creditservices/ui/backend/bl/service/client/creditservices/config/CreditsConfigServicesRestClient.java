package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.config;

import com.charter.payment.bl.common.rest.PaymentRestClientHelper;
import com.charter.payment.bl.common.rest.PaymentRestErrorHelper;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.mapper.CreditsQueryServicesMapper;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.*;

/**
 * CreditsQueryServicesRestClient
 */

@Slf4j
@Component
public class CreditsConfigServicesRestClient implements CreditsConfigServices {
    private final WebClient client;
    private final String resourceName = "credit-services-config-api";
    private final CreditsQueryServicesMapper mapper;
    private final CreditServicesAuthenticationHandler authHandler;

    @Autowired
    public CreditsConfigServicesRestClient(WebClient.Builder builder, CreditServicesUIBackendProperties properties,
                                           CreditsQueryServicesMapper mapper, CreditServicesAuthenticationHandler authHandler)
    {
        this.mapper = mapper;
        this.client = builder.baseUrl(properties.getCreditServicesQueryApiUrl()).build();
        this.authHandler = authHandler;
    }
}
