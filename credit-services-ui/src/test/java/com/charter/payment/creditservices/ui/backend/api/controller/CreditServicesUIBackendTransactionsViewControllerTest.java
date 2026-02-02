package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.client.repository.ApiPropertyConfigurationRepo;
import com.charter.payment.creditservices.ui.backend.api.config.CustomClientRegistrationRepositoryTestConfig;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodType;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOpsImpl;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerator;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.ReturnReasonCodeService;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.CreditsQueryServicesRestClient;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import com.charter.payment.creditservices.ui.backend.config.OrganizationConfiguration;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@RunWith(SpringRunner.class)
@WebMvcTest(CreditServicesUIBackendTransactionsViewController.class)
@AutoConfigureMockMvc(addFilters = false)
@ComponentScan(basePackageClasses = {
        ReportGenerator.class,
        ReturnReasonCodeService.class
})
public class CreditServicesUIBackendTransactionsViewControllerTest {
    @MockBean
    CreditServicesOps creditServicesViewOps;
    @Autowired
    ReportGenerator reportGenerator;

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
    DivisionUtility divisionUtility;
    @MockBean
    private CreditServicesAuthenticationHandler authHandler;
    @MockBean
    private OrganizationConfiguration organizationConfiguration;
    @Autowired
    MockMvc mockMvc;
    @MockBean
    private ChargebackSearchParamsModel mockSearchParamsModel;

    @Test
    public void testRetrieveTransactionsPass() throws Exception {
        ArchivedTransactionsListViewModel archivedTransactionsListViewModel = new ArchivedTransactionsListViewModel();
        archivedTransactionsListViewModel.setTransId("1234");
        SearchReturnModel<ArchivedTransactionsListViewModel> searchReturnModel = new SearchReturnModel<>();
        searchReturnModel.setRecords(Arrays.asList(archivedTransactionsListViewModel));
        User user = new User();
        user.setSelectedOrganization("Core");
        OrganizationConfiguration.OrgConfigs orgConfigs = new OrganizationConfiguration.OrgConfigs();
        orgConfigs.setPortals(List.of("transaction"));
        when(organizationConfiguration.getOrganizationConfigurations(any())).thenReturn(orgConfigs);
        when(authHandler.getCurrentUser()).thenReturn(user);
        when(creditServicesViewOps.retrieveArchivedTransactionsView(any())).thenReturn(searchReturnModel);

        mockMvc.perform(get("/api/transactions/v2")
                        .param("sps_trans_id", "1233")
                        .param("payment_method_type", "ALL")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect( status().isOk() )
                .andReturn();
    }
    @Test
    public void testGetTransactionPass() throws Exception {

        PaymentModel paymentModel = new PaymentModel();
        paymentModel.setCpsTransId("1234");
        ArchivedTransactionModel archivedTransactionModel = new ArchivedTransactionModel();
        archivedTransactionModel.setPaymentTransaction(paymentModel);
        User user = new User();
        user.setSelectedOrganization("Core");
        OrganizationConfiguration.OrgConfigs orgConfigs = new OrganizationConfiguration.OrgConfigs();
        orgConfigs.setPortals(List.of("transaction"));
        when(organizationConfiguration.getOrganizationConfigurations(any())).thenReturn(orgConfigs);
        when(authHandler.getCurrentUser()).thenReturn(user);
        when(creditServicesViewOps.retrieveArchivedTransactionView(any(),any(),any(),any())).thenReturn(archivedTransactionModel);

        mockMvc.perform(get("/api/transactions/v2/1234")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Test
    public void testGetRelatedPayments() throws Exception {

        APIResponseContainerModel<List<ArchivedTransactionsListViewModel>> transactionResults = new APIResponseContainerModel<>();
        List<ArchivedTransactionsListViewModel> responseReturned = new ArrayList<>();
        ArchivedTransactionsListViewModel archivedTransactionsListViewModel = new ArchivedTransactionsListViewModel();
        archivedTransactionsListViewModel.setTransId("1234");
        responseReturned.add(archivedTransactionsListViewModel);
        transactionResults.setBody(responseReturned);
        when(creditServicesViewOps.retrieveRelatedPaymentsView(any(), false,null)).thenReturn(transactionResults);
        mockMvc.perform(get("/related-payments")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

    }

    @Test
    public void testExportTransactionsGeneratePass() throws Exception {
        String searchIdentifier = "1234";
        User user = new User();
        user.setSelectedOrganization("Core");
        OrganizationConfiguration.OrgConfigs orgConfigs = new OrganizationConfiguration.OrgConfigs();
        orgConfigs.setPortals(List.of("transaction"));
        when(organizationConfiguration.getOrganizationConfigurations(any())).thenReturn(orgConfigs);
        when(authHandler.getCurrentUser()).thenReturn(user);
        // TODO : FIX This
        /*when(reportGenerator.getTransactionSearchResultsReport().startReportGeneration(any())).thenReturn("UUID.randomUUID().toString()");
        mockMvc.perform(get("/api/transactions/v2/export/generate")
                        .param("sps_trans_id", "1233")
                        .param("payment_method_type", "ALL")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();*/
    }

}
