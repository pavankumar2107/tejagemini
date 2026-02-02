package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.AllocationModel;
import com.charter.payment.creditservices.ui.backend.api.model.ArchivedRefundModel;
import com.charter.payment.creditservices.ui.backend.api.model.ArchivedTransactionModel;
import com.charter.payment.creditservices.ui.backend.bl.reports.mapper.TransactionSearchResultsReportMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.*;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = {CreditServicesArchivedTransactionQueryMapperImpl.class})
public class CreditServicesArchivedTransactionQueryMapperTest {

    @Autowired
    private CreditServicesArchivedTransactionQueryMapperImpl mapper;

    @Test
    public void shouldMapArchivedRefundResourcesToArchivedRefundModels() {
        NameResource name = new NameResource();
        name.setCombinedName("John James Jacobs");
        name.setForename("John");
        name.setMiddleName("James");
        name.setSurname("Jacobs");
        UserResource user = new UserResource();
        user.setUserId("1");
        user.setEmailAddress("user@gmail.com");
        user.setName(name);
        RefundRequestResource refundRequestResource = new RefundRequestResource();
        refundRequestResource.setRefundRequestId("ID");
        refundRequestResource.setReasonCode("Duplicate Payment");
        refundRequestResource.setRefundRequestType("Type");
        refundRequestResource.setRefundType("refundType");
        refundRequestResource.setCreatedBy(user);
        refundRequestResource.setAssignedTo(user);
        refundRequestResource.setApprovedBy(user);
        refundRequestResource.setHandledExternally(false);
        refundRequestResource.setOriginalDepositTransactionId("OrigId");
        refundRequestResource.setInitialRefundMethod(RefundMethodResource.ORIGINAL);

        Set<PaymentAllocationResource> allocationResources = new HashSet<>();
        PaymentAllocationResource allocationResource = new PaymentAllocationResource();
        allocationResource.setBillingAccountNumber("11223344");
        allocationResource.setSpectrumCoreDivisionId("MSP.001");
        allocationResource.setOriginalAmount(new BigDecimal(50));
        allocationResource.setAmount(new BigDecimal(50));
        allocationResources.add(allocationResource);

        refundRequestResource.setPaymentAllocations(allocationResources);

        ArchivedRefundModel archivedRefundModel = new ArchivedRefundModel();
        archivedRefundModel.setRefundRequestId("ID");
        archivedRefundModel.setReasonCode("Duplicate Payment");
        List<AllocationModel> allocationModels = new ArrayList<>();
        AllocationModel allocation = new AllocationModel();
        allocation.setBan("11223344");
        allocation.setScDivId("MSP.001");
        allocation.setOriginalAmount(new BigDecimal(50));
        allocation.setAmount(new BigDecimal(50));
        allocationModels.add(allocation);
        archivedRefundModel.setAllocations(allocationModels);

        ArchivedRefundModel mappedArchivedRefundModel = mapper.mapRefundRequestResourceToDomainRefund(refundRequestResource);

        Assert.assertEquals(archivedRefundModel.getAllocations(), mappedArchivedRefundModel.getAllocations());
        Assert.assertEquals(archivedRefundModel.getReasonCode(), mappedArchivedRefundModel.getReasonCode());
    }

}
