package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.client.repository.ApiPropertyConfigurationRepo;
import com.charter.payment.creditservices.ui.backend.api.config.CustomClientRegistrationRepositoryTestConfig;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerator;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportMapper;
import com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.ChargebackSearchResultsReport;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.ReturnReasonCodeService;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.CreditsQueryServicesRestClient;
import com.charter.payment.creditservices.ui.backend.config.OrganizationConfiguration;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@RunWith(SpringRunner.class)
@WebMvcTest(controllers = CreditServicesUIBackendChargebacksController.class)
@AutoConfigureMockMvc

@ComponentScan(basePackageClasses = {
        ReportMapper.class,
        ReturnReasonCodeService.class,
        CreditsQueryServicesRestClient.class
})
public class CreditServicesUIBackendChargebacksControllerTests {
    @Autowired
    private MockMvc mockMvc;
    @MockBean
    private ApiPropertyConfigurationRepo apiPropertyConfigurationRepo;
    @Autowired
    private ServiceConfigPropertyHelperServices configPropertyHelperServices;
    @MockBean
    private ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServicesImpl;
    @MockBean
    private OrganizationConfiguration organizationConfiguration;
    @MockBean
    DivisionUtility divisionUtility;

    @Autowired
    private CustomClientRegistrationRepositoryTestConfig customClientRegistrationRepository;


    @MockBean
    private CreditServicesOps mockCreditServicesOps;

    @MockBean
    private CreditServicesAuthenticationHandler authHandler;

    ClientRegistration clientRegistration ;


    @MockBean
    private ChargebackSearchParamsModel mockSearchParamsModel;
    @MockBean
    private ReportGenerator mockReportGenerator;
    @MockBean
    private ChargebackSearchResultsReport mockChargebackSearchResultsReport;
    @MockBean
    private CreditCardChargebackEventModel mockCardEventModel;
    @MockBean
    private CreditCardChargebackModel mockCardChargebackModel;

    private final String CHARGEBACKS_API_URL = "/api/chargebacks";

    @Test
    public void shouldCreateRecurringTransactionChargeback() throws Exception {
        PaymentModel pm = new PaymentModel();
        pm.setTimestamp(Instant.now());
        pm.setAmount(new BigDecimal(10.90));
        TransactionModel tm = new TransactionModel();
        tm.setPaymentTransaction(pm);
        //simulating id from getCurrentUserId()
        when(authHandler.getCurrentUserId()).thenReturn("oauth-uid-0000-1111");
        when(mockCreditServicesOps.retrieveTransaction(any())).thenReturn(tm);


        MvcResult result = mockMvc.perform(post(CHARGEBACKS_API_URL)
                .header("client-id", "JUNIT")
                .header("transaction-id", UUID.randomUUID().toString())
                .header("user-id", this.getClass().getSimpleName())
                .header("Accept", "application/json")
                .param("source", "AMEX")
                .param("authTransactionId", "RA6420039")
                .param("cardToken", "randomNumberString_16")
                .param("cardType", "VISA")
                .param("vendorReasonCode", "V_27")
                .param("chargebackDate", "2023-10-1")
                .param("chargebackAmount", String.valueOf(500))
                .param("responseDueDate", "2023-10-4")
                .param("sequenceNumber", "4321")
                .param("isInquiry", String.valueOf(false))
                .param("TDNumber", "TBD")
                .param("agentName", "First Last")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is2xxSuccessful())
                .andReturn();

        verify(mockCreditServicesOps).retrieveTransactionByAuthId("RA6420039");
        verify(mockCreditServicesOps).retrieveTransaction("RA6420039");
        verify(mockCreditServicesOps).uploadChargebackFile(any());
    }

    @Test
    public void shouldGetChargebacks() throws Exception {
        User user = new User();
        user.setSelectedOrganization("Core");
        OrganizationConfiguration.OrgConfigs orgConfigs = new OrganizationConfiguration.OrgConfigs();
        orgConfigs.setPortals(List.of("chargebacks"));

        when(organizationConfiguration.getOrganizationConfigurations(any())).thenReturn(orgConfigs);
        when(authHandler.getCurrentUser()).thenReturn(user);

        MvcResult result = mockMvc.perform(get(CHARGEBACKS_API_URL))
                .andExpect(status().is2xxSuccessful())
                .andReturn();
        verify(mockCreditServicesOps).retrieveChargebacks(any(ChargebackSearchParamsModel.class), any(Integer.class), any());
    }

    @Test
    public void shouldExportChargebacksGeneration() throws Exception {
        User user = new User();
        user.setSelectedOrganization("Core");

        when(authHandler.getCurrentUser()).thenReturn(user);

        when(mockReportGenerator.getChargebackSearchResultsReport()).thenReturn(mockChargebackSearchResultsReport);
        MvcResult result = mockMvc.perform(get(CHARGEBACKS_API_URL + "/export/generate"))
                .andExpect(status().is2xxSuccessful())
                .andReturn();
    }

    @Test
    public void testExportChargebacks() throws Exception {
        when(mockReportGenerator.getChargebackSearchResultsReport()).thenReturn(mockChargebackSearchResultsReport);
        MvcResult result = mockMvc.perform(get(CHARGEBACKS_API_URL + "/export")
                        .param("searchIdentifier", "searchId"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(content().contentType("text/csv"))
                .andReturn();
    }

    @Test
    public void testSetInquiryResponded() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        CreditServicesUIBackendChargebacksController.RespondedUpdate ru = new CreditServicesUIBackendChargebacksController.RespondedUpdate();
        ru.setResponded(true);
        when(mockCreditServicesOps.respondedToInquiry(any())).thenReturn(true);
        MvcResult result = mockMvc.perform(delete(CHARGEBACKS_API_URL + "/{chargebackId}/responded", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(ru)))
                .andExpect(status().is2xxSuccessful())
                .andReturn();
    }

    @Test
    public void testUpdateRepresentmentStattuse() throws Exception {
        when(mockCardEventModel.getChargebackEventTimestamp()).thenReturn(Instant.now());
        List<CreditCardChargebackEventModel> eventModelList = new ArrayList<>();
        eventModelList.add(mockCardEventModel);
        CreditCardChargebackModel newModel = new CreditCardChargebackModel();
        newModel.setEvents(eventModelList);
        when(mockCreditServicesOps.getChargeback(any())).thenReturn(newModel);
        mockMvc.perform(patch(CHARGEBACKS_API_URL + "/{chargebackId}/representment", "1")
                .param("representmentStatus", "CHALLENGED"))
                .andExpect(status().is2xxSuccessful())
                .andReturn();
    }

    @Test
    public void testSetChargebackAllocatoins() throws Exception {
        CreditCardChargebackModel cm = new CreditCardChargebackModel();
        cm.setManualAllocationRequired(true);
        when(mockCreditServicesOps.getChargeback(any())).thenReturn(cm);
        AllocationModel am = new AllocationModel();
        List<AllocationModel> allocations = new ArrayList<>();
        allocations.add(am);
        ObjectMapper mapper = new ObjectMapper();
        mockMvc.perform(put(CHARGEBACKS_API_URL + "/{chargebackId}/allocations", 1)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(allocations)))
                .andExpect(status().is2xxSuccessful())
                .andReturn();
        verify(mockCreditServicesOps).updateChargebackAllocations(any(String.class), any());
    }

    @Test
    public void testIngest() throws Exception {
        mockMvc.perform(post(CHARGEBACKS_API_URL + "/ingest")
                        .header("filename", "file")
                        .content("csv"))
                .andExpect(status().is2xxSuccessful())
                .andReturn();
        verify(mockCreditServicesOps).uploadChargebackFile(any());
    }


}
