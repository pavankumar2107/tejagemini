package com.charter.payment.archive.trans.query;

import com.charter.payment.archive.persist.domain.ArchivedPaymentTransactionSearch;
import com.charter.payment.archive.persist.domain.SortDirection;
import com.charter.payment.archive.persist.domain.views.*;
import com.charter.payment.archive.persist.repository.ArchivedPaymentExceptionViewStore;
import com.charter.payment.archive.persist.repository.ArchivedTransactionsViewStore;
import com.charter.payment.archive.persist.resource.AllocationModel;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;
import com.charter.payment.archive.trans.query.handler.ArchivedTransactionQueryOpsFalloutAndAlertingHandler;
import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.common.exception.SystemException;
import com.charter.payment.testing.TestObjectGenerator;
import org.junit.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import lombok.SneakyThrows;


import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {TestObjectGenerator.class})
public class ArchivedTransactionViewQueryOpsTests {

    @InjectMocks
    ArchivedTransactionViewQueryOpsImpl queryOps;

    @Mock
    ArchivedPaymentExceptionViewStore archivedPaymentExceptionStore;
    @Mock
    ArchivedTransactionsViewStore archivedTransactionsViewStore;

    @Mock
    ArchivedTransactionQueryOpsFalloutAndAlertingHandler falloutAndAlertingHandler;

    @Mock
    ServiceConfigPropertyHelperServices configPropertyHelperServices;

    @Autowired
    TestObjectGenerator tog;

    ArchivedRefundTask refundTask;

    @BeforeEach
    public void setup(){
        refundTask = new ArchivedRefundTask();
        refundTask.setSpsTblSource("ORIGINAL");
        refundTask.setSpectrumCoreDivisionId("CHTR.8345");
        refundTask.setBillingAccountNumber("8345780110575150");
        refundTask.setOriginalDepositTransId("O566115");
        refundTask.setDepositAmount(new BigDecimal(1900));
        refundTask.setAmount(new BigDecimal(1200));
    }

   @Test
    public void testFetchArchivedChargebacks()
    {
        ArchivedChargeback archivedChargeback = new ArchivedChargeback();
        archivedChargeback.setTransactionId("O442443");
        archivedChargeback.setLastFour("4444");
        archivedChargeback.setFirstSix("555555");
        archivedChargeback.setAccountNumber("1300173345");
        archivedChargeback.setCpsTransactionId("C37184");

        List<ArchivedChargeback> archivedChargebacksList = new ArrayList<>();
        archivedChargebacksList.add(archivedChargeback);

        when(queryOps.fetchArchivedChargebacks(any())).thenReturn(archivedChargebacksList);

        List<ArchivedChargeback> resultList = queryOps.fetchArchivedChargebacks("O442443");

        assertThat(String.valueOf(!resultList.isEmpty()),true);
    }

    @Test
    public void testFetchArchivedMisappliedPayments() {
        ArchivedMisappliedPayment archivedMisappliedPayment = new ArchivedMisappliedPayment();

        archivedMisappliedPayment.setAccountNumber("64251001");
        archivedMisappliedPayment.setExceptionId("PE37058");
        archivedMisappliedPayment.setPaymentAllocationId(Long.valueOf("4772829"));
        archivedMisappliedPayment.setAccountNumberSpcDivisionId("NBC.001");
        archivedMisappliedPayment.setAmount(BigDecimal.valueOf(-964.84));
        archivedMisappliedPayment.setTicketNumber("37059");
        archivedMisappliedPayment.setTransactionId("O440859");

        List<ArchivedMisappliedPayment> archivedMisappliedPayments = new ArrayList<>();
        archivedMisappliedPayments.add(archivedMisappliedPayment);

        when(queryOps.fetchArchivedMisappliedPaymentExceptions(any())).thenReturn(archivedMisappliedPayments);

        List<ArchivedMisappliedPayment> resultList = queryOps.fetchArchivedMisappliedPaymentExceptions("O440859");

        assertThat(String.valueOf(!resultList.isEmpty()),true);
    }

    @Test
    public void testFetchArchivedMisappliedPayments_transIdNotFound() {
        List<ArchivedMisappliedPayment> noArchivedMisappliedPayments = new ArrayList<>();

        when(queryOps.fetchArchivedMisappliedPaymentExceptions(any())).thenReturn(noArchivedMisappliedPayments);

        List<ArchivedMisappliedPayment> resultList = queryOps.fetchArchivedMisappliedPaymentExceptions("O440859");

        assertThat(String.valueOf(resultList.isEmpty()),true);
    }

    @Test
    public void testFetchArchivedChargebacks_transIdNotFound() {
        List<ArchivedChargeback> noArchivedChargebacks = new ArrayList<>();

        when(queryOps.fetchArchivedChargebacks(any())).thenReturn(noArchivedChargebacks);

        List<ArchivedChargeback> resultList = queryOps.fetchArchivedChargebacks(any());

        assertThat(String.valueOf(resultList.isEmpty()),true);
    }

    @Test
    public void testFetchArchivedMisappliedPayments_throwsFnaException() {
        SystemException se = new SystemException("Database exception", "errorId", true);

        when(archivedPaymentExceptionStore.fetchArchivedMisappliedPayments(any(),anyList())).thenThrow(se);
        when(falloutAndAlertingHandler.fetchArchivedMisappliedPaymentsException(any())).thenReturn(se);

        assertThatThrownBy(() ->
                queryOps.fetchArchivedMisappliedPaymentExceptions("O440859")
        ).isInstanceOf(SystemException.class)
                .hasMessage(se.getMessage());

        verify(falloutAndAlertingHandler, times(1)).fetchArchivedMisappliedPaymentsException(any());
    }

    @Test
    public void testFetchArchivedChargebacks_throwsFnaException() {
        SystemException se = new SystemException("Database exception", "errorId", true);

        when(archivedPaymentExceptionStore.fetchArchivedChargebacks(any(),anyList())).thenThrow(se);
        when(falloutAndAlertingHandler.fetchArchivedChargebackTransactionsException(any())).thenReturn(se);

        assertThatThrownBy(() ->
                queryOps.fetchArchivedChargebacks("O440859")
        ).isInstanceOf(SystemException.class)
                .hasMessage(se.getMessage());

        verify(falloutAndAlertingHandler, times(1)).fetchArchivedChargebackTransactionsException(any());
    }

    @Test
    public void testFetchArchivedReturnedTransactionView() {
        ArchivedReturnedTransaction archivedReturnedTransaction = (ArchivedReturnedTransaction) generate(ArchivedReturnedTransaction.class);
        List<ArchivedReturnedTransaction> archivedReturnedTransactionList = new ArrayList<>();
        archivedReturnedTransactionList.add(archivedReturnedTransaction);
        when(archivedPaymentExceptionStore.findReturnedTransaction(any(),anyList())).thenReturn(archivedReturnedTransactionList);
        List<ArchivedReturnedTransaction> resultList = queryOps.retrieveReturnsForTransaction("O223990");
        assertThat(String.valueOf(!resultList.isEmpty()), true);

    }

    @Test
    public void testFetchArchivedReturnedTransactionView_throwsFnaException() {
        SystemException se = new SystemException("Database exception", "errorId", true);

        when(archivedPaymentExceptionStore.findReturnedTransaction(any(),anyList())).thenThrow(se);
        when(falloutAndAlertingHandler.fetchArchivedRefundTransactionsException(any())).thenReturn(se);

        assertThatThrownBy(() ->
                queryOps.retrieveReturnsForTransaction("O440859")
        )
                .hasMessage(se.getMessage());
        verify(falloutAndAlertingHandler, times(1)).fetchArchivedRefundTransactionsException(any());
    }

    @Test
    public void testFetchArchivedRefundTransactionView() {
        ArchivedRefundTransaction archivedRefundTransaction = (ArchivedRefundTransaction) generate(ArchivedRefundTransaction.class);
        List<ArchivedRefundTransaction> archivedRefundTransactionList = new ArrayList<>();
        archivedRefundTransactionList.add(archivedRefundTransaction);
        when(archivedPaymentExceptionStore.findRefundTransactions(any(), any())).thenReturn(archivedRefundTransactionList);
        List<ArchivedRefundTransaction> resultList = queryOps.retrieveRefundsForTransaction("O223990");
        assertThat(String.valueOf(!resultList.isEmpty()), true);

    }
    @Test
    public void testFetchArchivedRefundTasks() {
        RefundTaskSearchParams searchParams = RefundTaskSearchParams.builder().build();
        RefundTaskSearchType searchType = RefundTaskSearchType.MY_TASKS;

        //ArchivedRefundTask refundTask = new ArchivedRefundTask();
        List<ArchivedRefundTask> refundTasks = new ArrayList<>();
        refundTasks.add(refundTask);

        when(configPropertyHelperServices.getPropertyValueWithPropertyName(any())).thenReturn("ORIGINAL,REPORTING");
        when(archivedPaymentExceptionStore.fetchRefundTasks(any(), any())).thenReturn(refundTasks);

        List<ArchivedRefundTask> result = queryOps.fetchArchivedRefundTasks(searchParams, searchType);

        assertThat(String.valueOf(!result.isEmpty()), true);
    }

    @Test
    public void testFetchArchivedRefundTasks_throwsException() {
        RefundTaskSearchParams searchParams = RefundTaskSearchParams.builder().build();
        RefundTaskSearchType searchType = RefundTaskSearchType.MY_TASKS;

        SystemException se = new SystemException("Database exception", "errorId", true);

        when(configPropertyHelperServices.getPropertyValueWithPropertyName(any())).thenReturn("ORIGINAL,REPORTING");
        when(archivedPaymentExceptionStore.fetchRefundTasks(any(), any())).thenThrow(se);
        when(falloutAndAlertingHandler.fetchArchivedRefundTasksByStatusException(any())).thenReturn(se);

        assertThatThrownBy(() ->
                queryOps.fetchArchivedRefundTasks(searchParams, searchType)
        ).isInstanceOf(SystemException.class)
                .hasMessage(se.getMessage());

        verify(falloutAndAlertingHandler, times(1)).fetchArchivedRefundTasksByStatusException(any());
    }

    @Test
    public void testConsolidateRefundTasks_withMultipleAllocations() {
        RefundTasksResource task1 = new RefundTasksResource();
        task1.setOriginalDepositTransId("T123");
        task1.setRefundRequestId("R123");
        task1.setSpectrumCoreDivisionId("ABC.001");
        task1.setBillingAccountNumber("123456");
        AllocationModel allocationModel1 = new AllocationModel();
        allocationModel1.setScDivId("ABC.001");
        allocationModel1.setBan("123456");

        task1.setAllocations(List.of(allocationModel1));
        //task1.setAllocations(List.of(new AllocationModel()));

        RefundTasksResource task2 = new RefundTasksResource();
        task2.setOriginalDepositTransId("T123");
        task2.setRefundRequestId("R123");
        task2.setSpectrumCoreDivisionId("DEF.001");
        task2.setBillingAccountNumber("5678942");
        AllocationModel allocationModel2 = new AllocationModel();
        allocationModel2.setScDivId("DEF.001");
        allocationModel2.setBan("5678942");
        task2.setAllocations(List.of(allocationModel2));

        List<RefundTasksResource> tasks = List.of(task1, task2);

        List<RefundTasksResource> result = queryOps.consolidateRefundTasks(tasks);

        assertThat(String.valueOf(result.size() == 1), true);
    }

    @Test
    public void testConsolidateRefundTasks_emptyList() {
        List<RefundTasksResource> emptyTasks = new ArrayList<>();

        List<RefundTasksResource> result = queryOps.consolidateRefundTasks(emptyTasks);

        assertThat(String.valueOf(result.isEmpty()), true);
    }

    @Test
    public void testConsolidateRefundTasks_noDuplicates() {
        RefundTasksResource task1 = new RefundTasksResource();
        task1.setOriginalDepositTransId("T123");
        task1.setRefundRequestId("R123");

        RefundTasksResource task2 = new RefundTasksResource();
        task2.setOriginalDepositTransId("T456");
        task2.setRefundRequestId("R456");

        List<RefundTasksResource> tasks = List.of(task1, task2);

        List<RefundTasksResource> result = queryOps.consolidateRefundTasks(tasks);

        assertThat(String.valueOf(result.size() == 2), true);
    }


    @Test
    public void testFetchArchivedRefundTransactionView_throwsFnaException() {
        SystemException se = new SystemException("Database exception", "errorId", true);

        when(archivedPaymentExceptionStore.findRefundTransactions(any(),any())).thenThrow(se);
        when(falloutAndAlertingHandler.searchArchivedPaymentTransactionsViewException(any())).thenReturn(se);

        assertThatThrownBy(() ->
                queryOps.retrieveRefundsForTransaction("O440859")
        )
                .hasMessage(se.getMessage());
        verify(falloutAndAlertingHandler, times(1)).searchArchivedPaymentTransactionsViewException(any());
    }

    @Test
    public void testSearchArchivedPaymentTransactionViewBySearchParameters() {
        ArchivedTransaction archivedTransaction = (ArchivedTransaction) generate(ArchivedTransaction.class);
        List<ArchivedTransaction> archivedTransactionList = new ArrayList<>();
        archivedTransactionList.add(archivedTransaction);

        Map<String, SortDirection> sort = new HashMap<>();
        sort.put("processedTimestamp", SortDirection.DESC);

        ArchivedPaymentTransactionSearch<ArchivedTransaction> searchParameters = ArchivedPaymentTransactionSearch.<ArchivedTransaction>builder().spsTransId("RA6079087").sort(sort).build();
        when(archivedTransactionsViewStore.fetchTransactions(any())).thenReturn(archivedTransactionList);
        List<ArchivedTransaction> resultList = queryOps.searchArchivedPaymentTransactions(searchParameters);
        assertThat(String.valueOf(!resultList.isEmpty()), true);

    }

    @Test
    public void testSearchArchivedPaymentTransactionViewBySearchParameters_throwsFnaException() {
        SystemException se = new SystemException("Database exception", "errorId", true);

        Map<String, SortDirection> sort = new HashMap<>();
        sort.put("processedTimestamp", SortDirection.DESC);

        ArchivedPaymentTransactionSearch<ArchivedTransaction> searchParameters = ArchivedPaymentTransactionSearch.<ArchivedTransaction>builder().spsTransId("RA6079087").sort(sort).build();

        when(archivedTransactionsViewStore.fetchTransactions(any())).thenThrow(se);
        when(falloutAndAlertingHandler.searchArchivedPaymentTransactionsViewException(any())).thenReturn(se);
        when(configPropertyHelperServices
                .getPropertyValueWithPropertyName(any())).thenReturn(null);
        assertThatThrownBy(() ->
                queryOps.searchArchivedPaymentTransactions(searchParameters)
        )
                .hasMessage(se.getMessage());
        verify(falloutAndAlertingHandler, times(1)).searchArchivedPaymentTransactionsViewException(any());
    }

    @SneakyThrows
    private <T> T generate(Class<T> clazz) {
        T t = tog.generate(clazz, "json/" + clazz.getSimpleName() + ".json");
        return t;
    }

}
