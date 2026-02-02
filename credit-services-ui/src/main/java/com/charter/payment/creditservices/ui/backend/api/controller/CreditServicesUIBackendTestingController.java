package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.bl.common.rest.PaymentRestClientHelper;
import com.charter.payment.creditservices.ui.backend.api.model.validator.permission.Permission;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;

@RestController
@RequestMapping("/api/testing")
public class CreditServicesUIBackendTestingController {
    private final WebClient client;

    @Autowired
    public CreditServicesUIBackendTestingController(
            WebClient.Builder builder,
            CreditServicesUIBackendProperties properties
    )
    {
        this.client = builder.baseUrl(properties.getCreditServicesIngestApiUrl()).build();
    }

    @PostMapping("/refunds/{refundRequestId}/exceptions/cause")
    @Permission(permission= PermissionList.CREDIT_SERVICES_TESTING_TESTER)
    public ResponseEntity<?> causeExceptionOnRefund(@PathVariable String refundRequestId) {
        ClientResponse response = client.post()
                .uri("/testing/exception/{refundRequestId}", refundRequestId)
                .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .block();

        return new ResponseEntity<>(response.statusCode());
    }

    @DeleteMapping("/refunds/{refundRequestId}/delete")
    @Permission(permission= PermissionList.CREDIT_SERVICES_TESTING_TESTER)
    public ResponseEntity<?> deletePendingRefundRequest(@PathVariable String refundRequestId) {

        ClientResponse response = client.delete()
                .uri("/testing")
                .headers(httpHeaders -> {
                    httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                    httpHeaders.put("super-secret-id", Collections.singletonList(refundRequestId));
                })
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .block();

        return new ResponseEntity<>(response.statusCode());
    }

    @DeleteMapping("/transactions/{transactionId}/refunds/delete")
    @Permission(permission= PermissionList.CREDIT_SERVICES_TESTING_TESTER)
    public ResponseEntity<?> deleteAllRefundsOnTransaction(@PathVariable String transactionId) {

        ClientResponse response = client.delete()
                .uri("/testing")
                .headers(httpHeaders -> {
                    httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders());
                    httpHeaders.put("super-secret-deposit-id", Collections.singletonList(transactionId));
                })
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .block();


        return new ResponseEntity<>(response.statusCode());
    }

    @PostMapping("/transactions/{transactionId}/generate/bad-data")
    @Permission(permission= PermissionList.CREDIT_SERVICES_TESTING_TESTER)
    public ResponseEntity<?> generateRefundWithMismatchedAllocations(@PathVariable String transactionId) {

        ClientResponse response = client.post()
                .uri("/testing/gen-bad-data/{transactionId}", transactionId)
                .headers(httpHeaders -> httpHeaders.putAll(PaymentRestClientHelper.createHttpHeaders()))
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .block();

        return new ResponseEntity<>(response.statusCode());
    }
}
