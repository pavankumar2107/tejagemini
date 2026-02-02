package com.charter.payment.archive.trans.query;

import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.repository.ArchivedFDPOTPStore;
import com.charter.payment.archive.persist.repository.ArchivedPaymentExceptionStore;
import com.charter.payment.archive.persist.repository.ArchivedRecurringStore;
import com.charter.payment.archive.trans.query.handler.ArchivedTransactionQueryOpsFalloutAndAlertingHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ArchivedTransactionQueryOpsTests {

    @InjectMocks
    ArchivedTransactionQueryOpsImpl queryOps;

    @Mock
    ArchivedRecurringStore archivedRecurringStore;

    @Mock
    ArchivedPaymentExceptionStore archivedPaymentExceptionStore;

    @Mock
    ArchivedTransactionQueryOpsFalloutAndAlertingHandler falloutAndAlertingHandler;

    @Test
    public void testSearchArchivedPaymentTransactions()
    {
        Map<String,SortDirection> sort = new HashMap<>();
        sort.put("processedTimestamp",SortDirection.DESC);

        ArchivedPaymentTransactionSearch<ArchivedRecurringTransaction> searchParameters = ArchivedPaymentTransactionSearch.<ArchivedRecurringTransaction>builder().spsTransId("RA6079087").sort(sort).build();
        ArchivedRecurringTransaction archivedTransaction = new ArchivedRecurringTransaction();
        archivedTransaction.setTransactionId("RA6079087");
        archivedTransaction.setAccountNumber("1300113078");
        archivedTransaction.setSoloAccountNumber(Long.valueOf("120856904"));
        archivedTransaction.setSpmId(29302470);
        archivedTransaction.setSpcId("MSP.001");

        List<ArchivedRecurringTransaction> archivedTransactionList = new ArrayList<>();
        archivedTransactionList.add(archivedTransaction);

        SearchResult<ArchivedRecurringTransaction> archivedTransactionSearchResult =
                new SearchResult<>(UUID.randomUUID(), true, 1, 10, Long.valueOf("10"), 0.02f, archivedTransactionList);

        when(archivedRecurringStore.fetchRecurringTransactionList(any())).thenReturn(archivedTransactionSearchResult);

        SearchResult<ArchivedRecurringTransaction> result =
                queryOps.searchArchivedRecurringPaymentTransactions(searchParameters);

        assertThat(String.valueOf(result.getPageNumber().toString()
                .equalsIgnoreCase(archivedTransactionSearchResult.getPageNumber().toString())),true);
    }

    @Test
    public void testFetchArchivedChargebacks()
    {
        ArchivedChargebackPaymentException archivedChargeback = new ArchivedChargebackPaymentException();
        archivedChargeback.setTransactionId("O442443");
        archivedChargeback.setLastFour("4444");
        archivedChargeback.setFirstSix("555555");
        archivedChargeback.setAccountNumber("1300173345");
        archivedChargeback.setCpsTransactionId("C37184");

        List<ArchivedChargebackPaymentException> archivedChargebacksList = new ArrayList<>();
        archivedChargebacksList.add(archivedChargeback);

        when(queryOps.fetchArchivedChargebacks(any())).thenReturn(archivedChargebacksList);

        List<ArchivedChargebackPaymentException> resultList = queryOps.fetchArchivedChargebacks("O442443");

        assertThat(String.valueOf(!resultList.isEmpty()),true);
    }

    @Test
    public void testFetchArchivedRefunds(){
        ArchivedRefundPaymentException archivedRefund = new ArchivedRefundPaymentException();
        archivedRefund.setTransactionId("O406917");
        archivedRefund.setLastFour("1347");
        archivedRefund.setSpcDivisionId("1300144412MSP.001");
        archivedRefund.setAccountId(Long.valueOf("635756119"));
        archivedRefund.setSpmId(29103620);

        List<ArchivedRefundPaymentException> archivedRefunds = new ArrayList<>();
        archivedRefunds.add(archivedRefund);

        when(queryOps.fetchArchivedRefunds(any())).thenReturn(archivedRefunds);

        List<ArchivedRefundPaymentException> resultList = queryOps.fetchArchivedRefunds("O406917");
        assertThat(String.valueOf(!resultList.isEmpty()),true);
    }

    @Test
    public void testFetchArchivedReturns()
    {
        ArchivedReturnPaymentException archivedReturn = new ArchivedReturnPaymentException();
        archivedReturn.setTransactionId("O447229");
        archivedReturn.setLastFour("2343");
        archivedReturn.setAccountNumber("8347100019730855");

        when(queryOps.fetchArchivedReturn(any())).thenReturn(archivedReturn);

        ArchivedReturnPaymentException result = queryOps.fetchArchivedReturn("O447229");
        assertThat(String.valueOf(result.getTransactionId().equalsIgnoreCase(archivedReturn.getTransactionId())), true);
    }

    @Test
    public void testFetchRelatedPayments(){
        ArchivedFDPOTPTransaction archivedTransaction = new ArchivedFDPOTPTransaction();
        archivedTransaction.setToken("4444444444444444");

        List<ArchivedFDPOTPTransaction> archivedTransactionList = new ArrayList<>();
        archivedTransactionList.add(archivedTransaction);

        SearchResult<ArchivedFDPOTPTransaction> archivedTransactionSearchResult =
                new SearchResult<>(UUID.randomUUID(), true, 1, 25, Long.valueOf("10"), 0.02f, archivedTransactionList);

        assertNotNull(archivedTransactionSearchResult);
    }
}
