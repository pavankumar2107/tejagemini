package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.client.repository.ApiPropertyConfigurationRepo;
import com.charter.payment.creditservices.ui.backend.api.config.CustomClientRegistrationRepositoryTestConfig;
import com.charter.payment.creditservices.ui.backend.api.model.NewMisappliedPaymentRequestModel;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOpsImpl;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.nio.charset.Charset;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@WebMvcTest(CreditServicesUIBackendMisappliedPaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
public class CreditServicesUIBackendMisappliedPaymentControllerTest {
    @MockBean
    CreditServicesOpsImpl creditServicesOps;
    @MockBean
    CreditServicesAuthenticationHandler creditServicesAuthenticationHandler;
    @Autowired
    CreditServicesUIBackendProperties creditServicesUIBackendProperties;

    @MockBean
    private ApiPropertyConfigurationRepo apiPropertyConfigurationRepo;
    @MockBean
    private ServiceConfigPropertyHelperServices configPropertyHelperServices;
    @MockBean
    private ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServicesImpl;
    @Autowired
    private CustomClientRegistrationRepositoryTestConfig customClientRegistrationRepository;


    @Autowired
    MockMvc mockMvc;

    @Test
    public void test_postMisappliedPaymentValidationFailure() throws Exception {
        NewMisappliedPaymentRequestModel misappliedPaymentRequest = new NewMisappliedPaymentRequestModel();

        String commentTooLong = "a".repeat(1001);
        misappliedPaymentRequest.setComment(commentTooLong);

        RequestBuilder request = MockMvcRequestBuilders.post("/api/misapplied-payments")
                .contentType(MediaType.APPLICATION_JSON)
                .characterEncoding(Charset.defaultCharset())
                .content(misappliedPaymentRequest.toString())
                ;

        mockMvc.perform(request)
                .andExpect( status().isBadRequest() )
                .andReturn();

        System.out.println(request);
    }

    @Test
    public void test_postMisappliedPaymentValidationPassWithAppropriateComment() throws Exception {
        NewMisappliedPaymentRequestModel misappliedPaymentRequest = new NewMisappliedPaymentRequestModel();
        String goodLengthComment = "a".repeat(1000);
        misappliedPaymentRequest.setComment(goodLengthComment);

        RequestBuilder request = MockMvcRequestBuilders.post("/api/misapplied-payments")
                .contentType(MediaType.APPLICATION_JSON)
                .characterEncoding(Charset.defaultCharset())
                .content(misappliedPaymentRequest.toString())
                ;

        mockMvc.perform(request)
                .andExpect( status().isOk() )
                .andReturn();
    }

    @Test
    public void test_postMisappliedPaymentValidationPassWithNoComment() throws Exception {
        NewMisappliedPaymentRequestModel misappliedPaymentRequest = new NewMisappliedPaymentRequestModel();

        RequestBuilder request = MockMvcRequestBuilders.post("/api/misapplied-payments")
                .contentType(MediaType.APPLICATION_JSON)
                .characterEncoding(Charset.defaultCharset())
                .content(misappliedPaymentRequest.toString())
                ;

        mockMvc.perform(request)
                .andExpect( status().isOk() )
                .andReturn();
    }
}
