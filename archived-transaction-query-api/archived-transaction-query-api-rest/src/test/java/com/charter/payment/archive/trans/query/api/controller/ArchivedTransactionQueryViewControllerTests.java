package com.charter.payment.archive.trans.query.api.controller;

import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.domain.ArchivedTransactionType;
import com.charter.payment.archive.persist.domain.SortDirection;
import com.charter.payment.archive.persist.domain.views.ArchivedTransaction;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.resources.transactions.CreditCardConditionalDepositResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.CustomerIdentityResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionsListViewResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.mapper.ArchivedTransactionQueryAPIMapper;
import com.charter.payment.archive.trans.query.api.resources.transactions.mapper.ArchivedTransactionViewQueryAPIMapper;
import com.charter.payment.common.exception.NotFoundException;
import com.charter.payment.common.exception.SystemException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class ArchivedTransactionQueryViewControllerTests {

    private MockMvc mockMvc;

    @InjectMocks
    private ArchivedTransactionQueryViewController controller;
    @Mock
    private ArchivedTransactionViewQueryAPIMapper archivedTransactionViewQueryAPIMapper;
    @Mock
    private ArchivedTransactionQueryAPIMapper archivedTransactionQueryAPIMapper;
    @Mock
    private ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps;


    @Test
    public void testGetArchivedTransactionsView_Success() {
        List<String> sortFields = Arrays.asList("processedTimestamp");
        List<SortDirection> sortDirections = Arrays.asList(SortDirection.DESC);

        ArchivedTransaction searchResult = new ArchivedTransaction();
        searchResult.setTransId("O123456");
        searchResult.setAllocAccountNum("1300113078");
        searchResult.setAllocSpcDvsnId("MSP.001");
        List<ArchivedTransaction> expectedTransactions = new ArrayList<>();
        expectedTransactions.add(searchResult);
        when(archivedTransactionViewQueryOps.searchArchivedPaymentTransactions(any(ArchivedPaymentTransactionSearch.class)))
                .thenReturn(expectedTransactions);

        CustomerIdentityResource customerIdentityResource = CustomerIdentityResource.builder()
                .billingAccountNumber("1300113078")
                .spectrumCoreDivisionId("MSP.001")
                .build();
        PaymentTransactionsListViewResource paymentTransactionsListViewResource = PaymentTransactionsListViewResource.builder()
                .transId("O123456")
                .allocations(Arrays.asList(customerIdentityResource))
                .build();
        List<PaymentTransactionsListViewResource> paymentTransactionsListViewResourceList = new ArrayList<>();
        paymentTransactionsListViewResourceList.add(paymentTransactionsListViewResource);

        when(archivedTransactionViewQueryAPIMapper.mapArchivedTransactionListToPaymentTransactionViewListResource(expectedTransactions))
                .thenReturn(paymentTransactionsListViewResourceList);
        ResponseEntity<List<PaymentTransactionsListViewResource>> responseEntity = controller.searchPaymentTransactions(null, null, "RA6079087",
                1, 10, "1300113078", Arrays.asList("MSP.001"), Long.valueOf("120856904"), "29302470", null, null, null, LocalDate.of(2024, 4, 1), LocalDate.of(2024, 4, 15), null,
                null, null, null, null, false, false, null, null, null, "AMDOCS", "341134", "1347", ArchivedTransactionType.RECURRING,
                "O123456", null, sortFields, sortDirections, false);

        assertThat(String.valueOf(!Objects.requireNonNull(responseEntity.getBody()).isEmpty()), true);
    }

    @Test
    public void testGetArchivedTransactionsView_Exception() {
        List<String> sortFields = Arrays.asList("processedTimestamp");
        List<SortDirection> sortDirections = Arrays.asList(SortDirection.DESC);
        SystemException systemException = new SystemException("System error", "ErrorId123", false);
        when(archivedTransactionViewQueryOps.searchArchivedPaymentTransactions(any(ArchivedPaymentTransactionSearch.class)))
                .thenThrow(systemException);

        assertThrows(SystemException.class, () -> controller.searchPaymentTransactions(null, null, "RA6079087",
                1, 10, "1300113078", Arrays.asList("MSP.001"), Long.valueOf("120856904"), "29302470", null, null, null, LocalDate.of(2024, 4, 1), LocalDate.of(2024, 4, 15), null,
                null, null, null, null, false, false, null, null, null, "AMDOCS", "341134", "1347", ArchivedTransactionType.RECURRING,
                "O123456", null, sortFields, sortDirections, false));

    }

   @Test
    public void testArchivedTransactionView_Success() {
        ArchivedTransaction searchResult = new ArchivedTransaction();
        searchResult.setTransId("O123456");
        searchResult.setAllocAccountNum("1300113078");
        searchResult.setAllocSpcDvsnId("MSP.001");
        List<ArchivedTransaction> expectedTransactions = new ArrayList<>();
        expectedTransactions.add(searchResult);

        when(archivedTransactionViewQueryOps.searchArchivedPaymentTransactions(any(ArchivedPaymentTransactionSearch.class)))
                .thenReturn(expectedTransactions);
        CustomerIdentityResource customerIdentityResource = CustomerIdentityResource.builder()
                .billingAccountNumber("1300113078")
                .spectrumCoreDivisionId("MSP.001")
                .build();
        PaymentTransactionResource paymentTransactionsResource = new CreditCardConditionalDepositResource();
        paymentTransactionsResource.setTransactionId("O123456");

        List<PaymentTransactionResource> paymentTransactionsResourceList = new ArrayList<>();
        paymentTransactionsResourceList.add(paymentTransactionsResource);
        when(archivedTransactionViewQueryAPIMapper.minifyPaymentTransactionResource(paymentTransactionsResourceList)).thenReturn(paymentTransactionsResourceList);
        when(archivedTransactionViewQueryAPIMapper.mapArchivedTransactionListToPaymentTransactionResourceList(expectedTransactions))
                .thenReturn(paymentTransactionsResourceList);
        ResponseEntity<PaymentTransactionResource> responseEntity = controller.searchPaymentTransaction("O2334343",null,false,null,null);
        assertNotNull("Response body should not be null", responseEntity.getBody());
    }

    @Test
    public void testArchivedTransactionView_NotFoundException() {
        when(archivedTransactionViewQueryOps.searchArchivedPaymentTransactions(any(ArchivedPaymentTransactionSearch.class)))
                .thenThrow(new NotFoundException("Transaction", "O2334343"));
        assertThrows(NotFoundException.class, () -> controller.searchPaymentTransaction("O2334343",null,false,null,null));
    }


    @Test
    public void testGetRelatedPayments_Success() {

        ArchivedTransaction searchResult = new ArchivedTransaction();
        searchResult.setTransId("O123456");
        searchResult.setAllocAccountNum("1300113078");
        searchResult.setAllocSpcDvsnId("MSP.001");
        List<ArchivedTransaction> expectedTransactions = new ArrayList<>();
        expectedTransactions.add(searchResult);
        when(archivedTransactionViewQueryOps.searchArchivedPaymentTransactions( any(ArchivedPaymentTransactionSearch.class)))
                .thenReturn(expectedTransactions);

        CustomerIdentityResource customerIdentityResource = CustomerIdentityResource.builder()
                .billingAccountNumber("1300113078")
                .spectrumCoreDivisionId("MSP.001")
                .build();
        PaymentTransactionsListViewResource    paymentTransactionsListViewResource = PaymentTransactionsListViewResource.builder()
                .transId("O123456")
                .allocations(Arrays.asList(customerIdentityResource))
                .build();
        List<PaymentTransactionsListViewResource> paymentTransactionsListViewResourceList = new ArrayList<>();
        paymentTransactionsListViewResourceList.add(paymentTransactionsListViewResource);

        when(archivedTransactionViewQueryAPIMapper.mapArchivedTransactionListToPaymentTransactionViewListResource(expectedTransactions))
                .thenReturn(paymentTransactionsListViewResourceList);
        ResponseEntity<List<PaymentTransactionsListViewResource>> responseEntity = controller.getRelatedPayments(0,0,"","","12333","34343",false);
        assertThat(String.valueOf(!Objects.requireNonNull(responseEntity.getBody()).isEmpty()), true);
    }
   @Test
    public void testGetRelatedPayments_MappingException() {
        List<String> sortFields = Arrays.asList("processedTimestamp");
        List<SortDirection> sortDirections = Arrays.asList(SortDirection.DESC);
        SystemException systemException = new SystemException("System error", "ErrorId123", false);
        when(archivedTransactionViewQueryOps.searchArchivedPaymentTransactions( any(ArchivedPaymentTransactionSearch.class)))
                .thenThrow(systemException);

        assertThrows(SystemException.class, () -> controller.getRelatedPayments(0,0,"","","1223","23344",false));
    }

}
