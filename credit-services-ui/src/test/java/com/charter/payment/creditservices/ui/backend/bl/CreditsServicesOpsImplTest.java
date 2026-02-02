package com.charter.payment.creditservices.ui.backend.bl;

import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.creditservices.ui.backend.api.model.AllocationModel;
import com.charter.payment.creditservices.ui.backend.api.model.NewMisappliedPaymentRequestModel;
import com.charter.payment.creditservices.ui.backend.api.model.constants.AdjustmentType;
import com.charter.payment.creditservices.ui.backend.api.model.mapper.CreditServicesUIBackendAPIMapper;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.ArchivedTransactionQueryServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.config.CreditsConfigServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.CreditsIngestServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.CreditsQueryServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.PaymentHelperServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.RestrictionsServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.OrganizationDivisions;
import com.charter.payment.creditservices.ui.backend.bl.service.client.spm.StoredPaymentMethodServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.TransactionQueryServices;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import com.charter.payment.paymentmethods.blacklist.client.BlacklistedPaymentMethodServices;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = {CreditServicesOpsImpl.class})
@RunWith(SpringRunner.class)
@EnableConfigurationProperties(CreditServicesUIBackendProperties.class)
public class CreditsServicesOpsImplTest {

    NewMisappliedPaymentRequestModel requestModel;
    @MockBean
    CreditsConfigServices creditsConfigServices;
    @MockBean
    CreditsQueryServices creditsQueryServices;
    @MockBean
    CreditsIngestServices creditsIngestServices;
    @MockBean
    TransactionQueryServices transactionQueryServices;
    @MockBean
    ArchivedTransactionQueryServices archivedTransactionQueryServices;
    @MockBean
    RestrictionsServices restrictionsServices;
    @MockBean
    PaymentHelperServices paymentHelperServices;
    @MockBean
    BlacklistedPaymentMethodServices blacklistServices;
    @MockBean
    StoredPaymentMethodServices storedPaymentMethodServices;
    @Autowired
    CreditServicesUIBackendProperties properties;
    @MockBean
    AuthenticationHandler authHandler;
    @MockBean
    CreditServicesUIBackendAPIMapper mapper;
    @MockBean
    ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServices;
    @MockBean
    DivisionUtility divisionUtility;
    @MockBean
    OrganizationDivisions organizationDivisions;
    @MockBean
    CreditServicesUIBackendProperties.Pagination pagination;
    @MockBean
    User user;

    @Autowired
    CreditServicesOpsImpl creditServicesOps;

    Map<String, List<String>> allowedOrgDivisions;

    @Before
    public void setup(){

        requestModel=new NewMisappliedPaymentRequestModel();

        AllocationModel allocationModel = new AllocationModel();
        allocationModel.setBan("112233445566");
        allocationModel.setScDivId("CHTR.8345");
        allocationModel.setAmount(new BigDecimal(100));
        allocationModel.setAdjustmentType(AdjustmentType.MISAPPLIED_PAYMENT);

        Set<AllocationModel> allocationModelSet = new HashSet<>();
        allocationModelSet.add(allocationModel);

        requestModel.setPaymentAllocations(allocationModelSet);

        List<String> coreDivisions = Arrays.asList("CHTR.8245","CHTR.8345");
        List<String> reachDivisions = Arrays.asList("RCH.001");

        allowedOrgDivisions = new HashMap<>();
        allowedOrgDivisions.put("Core",coreDivisions);
        allowedOrgDivisions.put("Reach",reachDivisions);
    }

    @Test
    public void validateMisappliedPaymentRequestSuccess()
    {
        when(authHandler.getCurrentUser()).thenReturn(user);
        when(user.getSelectedOrganization()).thenReturn("Core");
        when(organizationDivisions.getOrganizationDivisions(anyString())).thenReturn(allowedOrgDivisions);

        boolean result = creditServicesOps.validateMisappliedPaymentRequest(requestModel);
        assert(result);
    }

    @Test
    public void validateMisappliedPaymentRequestFailure()
    {
        when(authHandler.getCurrentUser()).thenReturn(user);
        when(user.getSelectedOrganization()).thenReturn("Reach");
        when(organizationDivisions.getOrganizationDivisions(anyString())).thenReturn(allowedOrgDivisions);

        boolean result = creditServicesOps.validateMisappliedPaymentRequest(requestModel);
        assert(!result);
    }

    @Test
    public void validateNullMisappliedPaymentRequest()
    {
        boolean result = creditServicesOps.validateMisappliedPaymentRequest(null);
        assert(!result);
    }

    @Test
    public void validateMisappliedPaymentRequestInvalidDivisionId()
    {
        NewMisappliedPaymentRequestModel requestModel =new NewMisappliedPaymentRequestModel();

        AllocationModel allocationModel = new AllocationModel();
        allocationModel.setBan("741852963321");
        allocationModel.setScDivId("CHTR.1111");
        allocationModel.setAmount(new BigDecimal(500));
        allocationModel.setAdjustmentType(AdjustmentType.MISAPPLIED_PAYMENT);

        Set<AllocationModel> allocationModelSet = new HashSet<>();
        allocationModelSet.add(allocationModel);

        requestModel.setPaymentAllocations(allocationModelSet);

        when(authHandler.getCurrentUser()).thenReturn(user);
        when(user.getSelectedOrganization()).thenReturn("Core");
        when(organizationDivisions.getOrganizationDivisions(anyString())).thenReturn(allowedOrgDivisions);

        boolean result = creditServicesOps.validateMisappliedPaymentRequest(requestModel);
        assert(!result);
    }

    @Test
    public void validateMisappliedPaymentRequestInvalidDivisionIdAndUserOrgCombo()
    {
        NewMisappliedPaymentRequestModel requestModel =new NewMisappliedPaymentRequestModel();

        AllocationModel allocationModel = new AllocationModel();
        allocationModel.setBan("85296314721");
        allocationModel.setScDivId("RCH.001");
        allocationModel.setAmount(new BigDecimal(1000));
        allocationModel.setAdjustmentType(AdjustmentType.MISAPPLIED_PAYMENT);

        Set<AllocationModel> allocationModelSet = new HashSet<>();
        allocationModelSet.add(allocationModel);

        requestModel.setPaymentAllocations(allocationModelSet);

        when(authHandler.getCurrentUser()).thenReturn(user);
        when(user.getSelectedOrganization()).thenReturn("Core");
        when(organizationDivisions.getOrganizationDivisions(anyString())).thenReturn(allowedOrgDivisions);

        boolean result = creditServicesOps.validateMisappliedPaymentRequest(requestModel);
        assert(!result);
    }
}
