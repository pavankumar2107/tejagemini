package com.charter.payment.creditservices.ui.backend.bl.service.client.spm;

import com.charter.payment.bl.common.rest.PaymentRestClientHelper;
import com.charter.payment.bl.common.rest.PaymentRestErrorHelper;
import com.charter.payment.bl.common.rest.annotation.HttpMethod;
import com.charter.payment.bl.common.rest.annotation.RestClient;
import com.charter.payment.bl.common.rest.annotation.RestClientOperation;
import com.charter.payment.common.Service;
import com.charter.payment.common.exception.NotFoundException;
import com.charter.payment.creditservices.ui.backend.api.model.AllocationModel;
import com.charter.payment.creditservices.ui.backend.api.model.PaymentMethodInfoModel;
import com.charter.payment.creditservices.ui.backend.bl.service.client.spm.mapper.StoredPaymentMethodServicesMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources.PaymentMethodResource;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Optional;

import static java.util.Objects.isNull;
import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@Component
@RestClient(thisService = Service.PE_INGEST, clientOf = Service.SPM)
public class StoredPaymentMethodServicesRestClient implements StoredPaymentMethodServices {
    private final WebClient webClient;
    private final StoredPaymentMethodServicesMapper mapper;

    @Autowired
    public StoredPaymentMethodServicesRestClient(WebClient.Builder builder,
                                                 StoredPaymentMethodServicesMapper mapper,
                                                 CreditServicesUIBackendProperties properties)
    {
        this.mapper = mapper;
        this.webClient = builder.baseUrl(properties.getStoredPaymentMethodsApiUrl()).build();
    }

    @Override
    @RestClientOperation(httpMethod = HttpMethod.GET, endpoint = "/{spmId}", description = "Retrieve SPM by ID={spmId}")
    public PaymentMethodInfoModel getPaymentMethodById(String spmId, AllocationModel account) {
        try {
            return Optional.ofNullable(
                    webClient.get()
                            .uri("/{spmID}", spmId)
                            .headers(httpHeaders -> httpHeaders.putAll(getDefaultAndAdditiveHeaders(account)))
                            .retrieve()
                            .bodyToMono(PaymentMethodResource.class)
                            .block()
            ).map(mapper::mapPaymentMethodResourceToDomain)
                    .orElseThrow(() -> new NotFoundException("SPM", spmId));
        } catch (WebClientResponseException e) {
            throw handleResponseException(spmId, e);
        }
    }

    // Helper method to add the passed in headers
    private HttpHeaders getDefaultAndAdditiveHeaders(AllocationModel account) {
        HttpHeaders headers = PaymentRestClientHelper.createHttpHeaders();
        if (!isEmpty(account.getBan()))
            headers.add("biller-account-number", account.getBan());
        if (!isEmpty(account.getScDivId()))
            headers.add("spc-division-number", account.getScDivId());
        if (!isNull(account.getSoloAccountNumber()))
            headers.add("solo-account-id", String.valueOf(account.getSoloAccountNumber()));

        headers.add("source-system", "SPS");

        return headers;
    }

    private RuntimeException handleResponseException(String spmId, WebClientResponseException e) {
        return e.getStatusCode() == HttpStatus.NOT_FOUND ? new NotFoundException("Stored Payment Method", spmId) :
                PaymentRestErrorHelper.handleWebClientResponseException(e, Service.SPM.toString());
    }
}
