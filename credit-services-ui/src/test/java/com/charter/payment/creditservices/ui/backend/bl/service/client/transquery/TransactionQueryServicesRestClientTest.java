package com.charter.payment.creditservices.ui.backend.bl.service.client.transquery;

import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.client.repository.ApiPropertyConfigurationRepo;
import com.charter.payment.creditservices.ui.backend.api.model.TransactionModel;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.mapper.CreditServicesTransactionQueryMapper;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import org.apache.commons.io.FileUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.charset.Charset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(SpringRunner.class)
@SpringBootTest
public class TransactionQueryServicesRestClientTest {
    TransactionQueryServicesRestClient client;
    @Autowired
    CreditServicesUIBackendProperties properties;
    @Autowired
    CreditServicesTransactionQueryMapper mapper;

    @MockBean
    private ApiPropertyConfigurationRepo apiPropertyConfigurationRepo;
    @MockBean
    private ServiceConfigPropertyHelperServices configPropertyHelperServices;
    @MockBean
    private ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServicesImpl;
    @MockBean
    private DivisionUtility divisionUtility;

    @Mock
    ExchangeFunction exchangeFunction;
    WebClient.Builder webClientBuilder;

    @Autowired
    ResourceLoader resourceLoader;

    @Before()
    public void setUp(){
        webClientBuilder = WebClient.builder().exchangeFunction(exchangeFunction);
        client = new TransactionQueryServicesRestClient(webClientBuilder, properties, mapper, serviceConfigPropertyHelperServicesImpl);
    }

    /*
     * returning a transaction with the following property should return the transaction
     * status = COMPLETE
     *
     * TODO: SPS-784 - use TOG
     */
    @Test
    public void test_TransSearchReturnTransaction() throws IOException {
        String jsonResponse = FileUtils.readFileToString(
                resourceLoader.getResource("classpath:json/completeTransactionSearchResult.json").getFile(),
                Charset.defaultCharset()
        );

        ClientResponse response = ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body( jsonResponse )
                .build();

        when(exchangeFunction.exchange(any(ClientRequest.class)))
                .thenReturn(Mono.just(response));

        TransactionModel transaction = client.retrieveTransaction("0123");
        assertThat(transaction).isNotNull();
    }

    /*
     * returning a transaction with the following property should return null
     * status = PENDING
     *
     * TODO: SPS-784 - use TOG
     */
    @Test
    public void test_TransSearchFailOnPendingTransaction() throws IOException {
        String jsonResponse = FileUtils.readFileToString(
                resourceLoader.getResource("classpath:json/pendingTransactionSearchResult.json").getFile(),
                Charset.defaultCharset()
        );

        ClientResponse response = ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body( jsonResponse )
                .build();

        when(exchangeFunction.exchange(any(ClientRequest.class)))
                .thenReturn(Mono.just(response));

        TransactionModel transaction = client.retrieveTransaction("0123");
        assertThat(transaction).isNull();
    }
}
