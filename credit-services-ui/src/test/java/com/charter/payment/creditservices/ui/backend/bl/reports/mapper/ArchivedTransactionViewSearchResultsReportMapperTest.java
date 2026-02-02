package com.charter.payment.creditservices.ui.backend.bl.reports.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.CCType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentDepositType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodIdentifier;
import com.charter.payment.creditservices.ui.backend.api.model.constants.TransactionStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(MockitoJUnitRunner.class)
public class ArchivedTransactionViewSearchResultsReportMapperTest {

    private ArchivedTransactionViewSearchResultsReportMapper mapper;
    @Before
    public void intialize(){
        mapper = new ArchivedTransactionViewSearchResultsReportMapper();
    }


    @Test
    public void test_archivedTransactionViewSearchResultsReportMapper_success(){
        ArchivedTransactionsListViewModel archivedTransactionModel = createArchivedTransactionModel();
        archivedTransactionModel.setDate(Instant.now());
        List<String> results =  mapper.map(Arrays.asList(archivedTransactionModel));
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        assertThat(exportedTransAsString)
                .doesNotContain("EXPORT_FAILED")
                .contains(archivedTransactionModel.getAuthCode())
                .contains(archivedTransactionModel.getHolderName())
                .contains(archivedTransactionModel.getPaymentType())
                .contains(archivedTransactionModel.getLastFour())
                .contains(archivedTransactionModel.getToken())
                .contains(archivedTransactionModel.getPymtMethodType())
                .contains(archivedTransactionModel.getProviderRefTxnId())
                .contains(archivedTransactionModel.getIdentityGuid())
                .contains(archivedTransactionModel.getPreferredUsername())
                .contains(archivedTransactionModel.getIpAddress())
                .contains(archivedTransactionModel.getDeviceFingerPrint())
                .contains(archivedTransactionModel.getDeviceId())
                .contains(archivedTransactionModel.getAllocations().get(0).getBillingAccountNumber())
                .contains(archivedTransactionModel.getAllocations().get(0).getSpectrumCoreDivisionId())
                .contains(archivedTransactionModel.getAmount().toString())
                .contains(archivedTransactionModel.getChannel())
                .contains(archivedTransactionModel.getExceptionStatus());
    }

    @Test
    public void test_archivedTransactionViewSearchResultsReportMapper_exception(){
        ArchivedTransactionsListViewModel archivedTransactionModel = createArchivedTransactionModel();

        List<String> results =  mapper.map(Arrays.asList(archivedTransactionModel));
        assertThat(results).isNotEmpty();
        String exportedTransAsString = results.get(0);
        assertThat(exportedTransAsString)
                .contains("EXPORT_FAILED");
    }
    private ArchivedTransactionsListViewModel createArchivedTransactionModel()
    {
        ArchivedTransactionsListViewModel archivedTransactionModel = new ArchivedTransactionsListViewModel();
        CustomerIdentityModel customerIdentityModel = new CustomerIdentityModel();
        customerIdentityModel.setSpectrumCoreDivisionId(UUID.randomUUID().toString());
        customerIdentityModel.setBillingAccountNumber(UUID.randomUUID().toString());
        archivedTransactionModel.setAllocations(Arrays.asList(customerIdentityModel));
        archivedTransactionModel.setAmount(new BigDecimal("100.00"));
        archivedTransactionModel.setAuthCode(UUID.randomUUID().toString());
        archivedTransactionModel.setChannel(UUID.randomUUID().toString());
        archivedTransactionModel.setDate(Instant.now());
        archivedTransactionModel.setExceptionStatus(UUID.randomUUID().toString());
        archivedTransactionModel.setHolderName(UUID.randomUUID().toString());
        archivedTransactionModel.setIdentityGuid(UUID.randomUUID().toString());
        archivedTransactionModel.setIpAddress(UUID.randomUUID().toString());
        archivedTransactionModel.setLastFour(UUID.randomUUID().toString());
        archivedTransactionModel.setPaymentType(UUID.randomUUID().toString());
        archivedTransactionModel.setPymtMethodType(UUID.randomUUID().toString());
        archivedTransactionModel.setProviderRefTxnId(UUID.randomUUID().toString());
        archivedTransactionModel.setPreferredUsername(UUID.randomUUID().toString());
        archivedTransactionModel.setToken(UUID.randomUUID().toString());
        archivedTransactionModel.setTransId(UUID.randomUUID().toString());
        archivedTransactionModel.setDeviceFingerPrint(UUID.randomUUID().toString());
        archivedTransactionModel.setDeviceId(UUID.randomUUID().toString());
        return archivedTransactionModel;
    }

}
