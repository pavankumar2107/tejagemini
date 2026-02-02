package com.charter.payment.archive.trans.query.api.controller;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOps;
import com.charter.payment.archive.trans.query.api.resources.transactions.CreditCardConditionalDepositResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.mapper.ArchivedTransactionQueryAPIMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import resources.UtilityTestMapper;

import java.time.LocalDate;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ArchivedTransactionQueryControllerTests {

    @InjectMocks
    ArchivedTransactionQueryController controller;

    @Mock
    ArchivedTransactionQueryOps queryOps;

    @Mock
    ArchivedTransactionQueryAPIMapper mapper;

    @Mock
    UtilityTestMapper utilityTestMapper;

    @Test
    public void testSearchArchivedRecurringPaymentTransactions()
    {
        List<String> sortFields = Arrays.asList("processedTimestamp");
        List<SortDirection> sortDirections = Arrays.asList(SortDirection.DESC);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("transaction-id", "RA6079087");
        request.addHeader("page-number", 1);
        request.addHeader("page-size", 10);
        request.addHeader("billing-account-number","1300113078");
        request.addHeader("spc-division-number","MSP.001");
        request.addHeader("spm-id","29302470");
        request.addHeader("first-six","341134");
        request.addHeader("last-four","1347");
        request.addHeader("channel","AMDOCS");
        request.addHeader("solo-account-id","120856904");
        request.addHeader("sort-fields",sortFields);
        request.addHeader("sort-directions",sortDirections);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        ArchivedPaymentTransactionSearch searchParameters = ArchivedPaymentTransactionSearch.builder().spsTransId("1234").build();
        ArchivedRecurringTransaction archivedRecurringTransaction = new ArchivedRecurringTransaction();
        archivedRecurringTransaction.setTransactionId("RA6079087");
        archivedRecurringTransaction.setAccountNumber("1300113078");
        archivedRecurringTransaction.setSoloAccountNumber(Long.valueOf("120856904"));
        archivedRecurringTransaction.setSpmId(29302470);
        archivedRecurringTransaction.setSpcId("MSP.001");


        List<ArchivedRecurringTransaction> archivedTransactionList = new ArrayList<>();
        archivedTransactionList.add(archivedRecurringTransaction);

        SearchResult<ArchivedRecurringTransaction> archivedTransactionSearchResult =
                new SearchResult<>(UUID.randomUUID(), true, 1, 10, Long.valueOf("10"), 0.02f, archivedTransactionList);

        List<PaymentTransactionResource> resultList = new ArrayList<>();
        CreditCardConditionalDepositResource ccCondDepositResource = new CreditCardConditionalDepositResource();
        ccCondDepositResource.setTransactionId("RA6079087");

        resultList.add(ccCondDepositResource);

        when(queryOps.searchArchivedRecurringPaymentTransactions(any(ArchivedPaymentTransactionSearch.class))).thenReturn(archivedTransactionSearchResult);
        when(mapper.mapArchivedRecurringTransactionListToPaymentTransactionResourceList(archivedTransactionSearchResult.getResults())).thenReturn(resultList);

        ResponseEntity<List<PaymentTransactionResource>> responseEntity = controller.searchPaymentTransactions(null,null,"RA6079087",
                1,10,"1300113078",Arrays.asList("MSP.001"),Long.valueOf("120856904"),"29302470",null,null,null, LocalDate.of(2024,4,1),LocalDate.of(2024,4,15),null,
                null,null,null,null, false, false,null,null,null,"AMDOCS","341134","1347",ArchivedTransactionType.RECURRING,
                request.getHeader("transaction-id"), null, sortFields, sortDirections,false);

        assertThat(String.valueOf(!Objects.requireNonNull(responseEntity.getBody()).isEmpty()), true);
    }

    @Test
    public void testSearchArchivedFDPOTPPaymentTransactions()
    {
        List<String> sortFields = Arrays.asList("processedTimestamp");
        List<SortDirection> sortDirections = Arrays.asList(SortDirection.DESC);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("transaction-id", "O123456");
        request.addHeader("page-number", 1);
        request.addHeader("page-size", 10);
        request.addHeader("billing-account-number","1300113078");
        request.addHeader("spc-division-number","MSP.001");
        request.addHeader("spm-id","29302470");
        request.addHeader("first-six","341134");
        request.addHeader("last-four","1347");
        request.addHeader("channel","AMDOCS");
        request.addHeader("solo-account-id","120856904");
        request.addHeader("sort-fields",sortFields);
        request.addHeader("sort-directions",sortDirections);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        ArchivedPaymentTransactionSearch searchParameters = ArchivedPaymentTransactionSearch.builder().spsTransId("5678").build();
        ArchivedFDPOTPTransaction archivedFDPOTPTransaction = new ArchivedFDPOTPTransaction();
        archivedFDPOTPTransaction.setFdpOtpid(Long.valueOf("123456"));
        archivedFDPOTPTransaction.setAccountNumber("1300113078");
        archivedFDPOTPTransaction.setSoloAccountNumber(Long.valueOf("120856904"));
        archivedFDPOTPTransaction.setSpmId(29302470);
        archivedFDPOTPTransaction.setSpcId("MSP.001");


        List<ArchivedFDPOTPTransaction> archivedTransactionList = new ArrayList<>();
        archivedTransactionList.add(archivedFDPOTPTransaction);

        SearchResult<ArchivedFDPOTPTransaction> archivedTransactionSearchResult =
                new SearchResult<>(UUID.randomUUID(), true, 1, 10, Long.valueOf("10"), 0.02f, archivedTransactionList);

        List<PaymentTransactionResource> resultList = new ArrayList<>();
        CreditCardConditionalDepositResource ccCondDepositResource = new CreditCardConditionalDepositResource();
        ccCondDepositResource.setTransactionId("O123456");

        resultList.add(ccCondDepositResource);

        when(queryOps.searchArchivedFDPOTPPaymentTransactions(any(ArchivedPaymentTransactionSearch.class))).thenReturn(archivedTransactionSearchResult);
        when(mapper.mapArchivedFDPOTPTransactionListToPaymentTransactionResourceList(archivedTransactionSearchResult.getResults())).thenReturn(resultList);

        ResponseEntity<List<PaymentTransactionResource>> responseEntity = controller.searchPaymentTransactions(null,null,"O123456",
                1,10,"1300113078",Arrays.asList("MSP.001"),Long.valueOf("120856904"),"29302470",null,null,null, LocalDate.of(2024,4,1),LocalDate.of(2024,4,15),null,
                null,null,null,null, false, false,null,null,null,"AMDOCS","341134","1347",ArchivedTransactionType.FDP_OTP,
                request.getHeader("transaction-id"), null, sortFields, sortDirections,false);

        assertThat(String.valueOf(!Objects.requireNonNull(responseEntity.getBody()).isEmpty()), true);
    }


    @Test
    public void testSearchArchivedFDPOTPRecurringPaymentTransactions()
    {
        List<String> sortFields = Arrays.asList("processedTimestamp");
        List<SortDirection> sortDirections = Arrays.asList(SortDirection.DESC);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("transaction-id", "O987654");
        request.addHeader("page-number", 1);
        request.addHeader("page-size", 10);
        request.addHeader("billing-account-number","1300113078");
        request.addHeader("spc-division-number","MSP.001");
        request.addHeader("spm-id","29302470");
        request.addHeader("first-six","341134");
        request.addHeader("last-four","1347");
        request.addHeader("channel","AMDOCS");
        request.addHeader("solo-account-id","120856904");
        request.addHeader("sort-fields",sortFields);
        request.addHeader("sort-directions",sortDirections);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        //ArchivedPaymentTransactionSearch searchParameters = ArchivedPaymentTransactionSearch.builder().spsTransId("9012").build();
        ArchivedFDPOTPRecurringTransaction archivedFDPOTPRecurringTransaction = new ArchivedFDPOTPRecurringTransaction();
        archivedFDPOTPRecurringTransaction.setTransactionId("O123456"); ; ;
        archivedFDPOTPRecurringTransaction.setAccountNumber("1300113078");
        archivedFDPOTPRecurringTransaction.setSoloAccountNumber(Long.valueOf("120856904"));
        archivedFDPOTPRecurringTransaction.setSpmId(29302470);
        archivedFDPOTPRecurringTransaction.setSpcId("MSP.001");


        List<ArchivedFDPOTPRecurringTransaction> archivedTransactionList = new ArrayList<>();
        archivedTransactionList.add(archivedFDPOTPRecurringTransaction);

        SearchResult<ArchivedFDPOTPRecurringTransaction> archivedTransactionSearchResult =
                new SearchResult<>(UUID.randomUUID(), true, 1, 10, Long.valueOf("10"), 0.02f,
                        archivedTransactionList);

        List<PaymentTransactionResource> resultList = new ArrayList<>();
        CreditCardConditionalDepositResource ccCondDepositResource = new CreditCardConditionalDepositResource();
        ccCondDepositResource.setTransactionId("O123456");
        resultList.add(ccCondDepositResource);

        when(queryOps.searchArchivedFDPOTPRecurringPaymentTransactions(any(ArchivedPaymentTransactionSearch.class))).thenReturn(archivedTransactionSearchResult);
        lenient().when(utilityTestMapper.mapArchivedFDPOTPRecurringTransactionListToPaymentTransactionResourceList(archivedTransactionSearchResult.getResults())).thenReturn(resultList);

        ResponseEntity<List<PaymentTransactionResource>> responseEntity = controller.searchPaymentTransactions(null,null,"O987654",
                1,10,"1300113078",Arrays.asList("MSP.001"),Long.valueOf("120856904"),"29302470",null,null,null, LocalDate.of(2024,4,1),LocalDate.of(2024,4,15),null,
                null,null,null,null, false, false,null,null,null,"AMDOCS","341134","1347",ArchivedTransactionType.ALL,
                request.getHeader("transaction-id"), null, sortFields, sortDirections,false);

        assertThat(String.valueOf(!Objects.requireNonNull(responseEntity.getBody()).isEmpty()), true);
    }
}
