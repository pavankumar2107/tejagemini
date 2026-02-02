package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery;

import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.client.repository.ApiPropertyConfigurationRepo;
import com.charter.payment.creditservices.ui.backend.api.model.APIResponseContainerModel;
import com.charter.payment.creditservices.ui.backend.api.model.ArchivedTransactionModel;
import com.charter.payment.creditservices.ui.backend.api.model.ArchivedTransactionsListViewModel;
import com.charter.payment.creditservices.ui.backend.api.model.TransactionSearchParamsModel;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.TransactionType;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.mapper.CreditServicesArchivedTransactionQueryMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.mapper.CreditServicesArchivedTransactionViewQueryMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.mapper.CreditsQueryServicesMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.PaymentTransactionStatusResource;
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

import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(SpringRunner.class)
@SpringBootTest
public class ArchivedTransactionQueryServicesRestClientTest {
    ArchivedTransactionQueryServicesRestClient client;
    @Autowired
    CreditServicesArchivedTransactionQueryMapper transactionQueryMapper;
    @Autowired
    CreditServicesArchivedTransactionViewQueryMapper creditServicesArchivedTransactionViewQueryMapper;
    @MockBean
    private ApiPropertyConfigurationRepo apiPropertyConfigurationRepo;
    @MockBean
    private ServiceConfigPropertyHelperServices configPropertyHelperServices;
    @MockBean
    private ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServicesImpl;
    @MockBean
    private DivisionUtility divisionUtility;
    @Autowired
    CreditServicesUIBackendProperties properties;
    @Autowired
    CreditsQueryServicesMapper paymentExceptionsMapper;
    @Mock
    ExchangeFunction exchangeFunction;
    WebClient.Builder webClientBuilder;
    @MockBean
    private CreditServicesAuthenticationHandler authHandler;

    @Autowired
    ResourceLoader resourceLoader;

    @Before()
    public void setUp() {
        webClientBuilder = WebClient.builder().exchangeFunction(exchangeFunction);
        client = new ArchivedTransactionQueryServicesRestClient(webClientBuilder, properties, transactionQueryMapper, paymentExceptionsMapper, serviceConfigPropertyHelperServicesImpl, authHandler,creditServicesArchivedTransactionViewQueryMapper);
    }

    @Test
    public void test_retrieveTransactionView() throws Exception{
        String jsonResponse = FileUtils.readFileToString(
                resourceLoader.getResource("classpath:json/singleTransactionView.json").getFile(),
                Charset.defaultCharset()
        );
        ClientResponse response = ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body( jsonResponse )
                .build();

        when(exchangeFunction.exchange(any(ClientRequest.class)))
                .thenReturn(Mono.just(response));
        ArchivedTransactionModel result = client.retrieveTransactionView("O707801",any(),any(),any());
        assertThat(result.getPaymentTransaction().getCpsTransId()).isEqualTo("O707801");
    }

    @Test
    public void test_retrieveTransactionsView() throws Exception{
        String jsonResponse = FileUtils.readFileToString(
                resourceLoader.getResource("classpath:json/paymentTransactionViewResource.json").getFile(),
                Charset.defaultCharset()
        );
        ClientResponse response = ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body( jsonResponse )
                .build();
        when(exchangeFunction.exchange(any(ClientRequest.class)))
                .thenReturn(Mono.just(response));
        TransactionSearchParamsModel searchParams = new TransactionSearchParamsModel("RCH.001", null,null,"O399902",null,null,
                null, null,null,null,null,null, Arrays.asList(PaymentMethodType.ALL)
                , TransactionType.ALL, Arrays.asList(PaymentTransactionStatusResource.COMPLETE),true,null,null,
                null);
        List<ArchivedTransactionsListViewModel> result = client.retrieveTransactionsView(searchParams);
        assertThat(result.size()).isEqualTo(1);
    }

    @Test
    public void test_retrieveRelatedPaymentsView() throws Exception {
        String jsonResponse = FileUtils.readFileToString(
                resourceLoader.getResource("classpath:json/relatedPaymentsView.json").getFile(),
                Charset.defaultCharset()
        );
        ClientResponse response = ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(jsonResponse)
                .build();
        when(exchangeFunction.exchange(any(ClientRequest.class)))
                .thenReturn(Mono.just(response));
        APIResponseContainerModel<List<ArchivedTransactionsListViewModel>> result = client.retrieveRelatedPaymentsView("O707801", "", "", false);
        assertThat(result.getBody().size()).isEqualTo(1);
    }

}
