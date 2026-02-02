package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.views.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArchivedPaymentExceptionViewStoreTest {
    private ArchivedPaymentExceptionViewStore store;

    @BeforeEach
    void setUp() {
        store = Mockito.mock(ArchivedPaymentExceptionViewStore.class);
    }

    @Test
    void testFindRefundTransactions() {
        String transactionId = "txn123";
        ArchivedRefundTransaction refund1 = mock(ArchivedRefundTransaction.class);
        ArchivedRefundTransaction refund2 = mock(ArchivedRefundTransaction.class);
        List<String> allowedTblSources = Arrays.asList("ORIGINAL", "REPORTING");
        List<ArchivedRefundTransaction> expected = List.of(refund1, refund2);

        when(store.findRefundTransactions(transactionId, allowedTblSources)).thenReturn(expected);

        List<ArchivedRefundTransaction> result = store.findRefundTransactions(transactionId, allowedTblSources);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(refund1));
        assertTrue(result.contains(refund2));
        verify(store, times(1)).findRefundTransactions(transactionId, allowedTblSources);
    }

    @Test
    void testFindReturnedTransaction() {
        String transactionId = "txn456";
        ArchivedReturnedTransaction returned1 = mock(ArchivedReturnedTransaction.class);
        ArchivedReturnedTransaction returned2 = mock(ArchivedReturnedTransaction.class);
        List<ArchivedReturnedTransaction> expected = List.of(returned1, returned2);

        when(store.findReturnedTransaction(transactionId, new ArrayList<>())).thenReturn(expected);

        List<ArchivedReturnedTransaction> result = store.findReturnedTransaction(transactionId, new ArrayList<>());
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(returned1));
        assertTrue(result.contains(returned2));
        verify(store, times(1)).findReturnedTransaction(transactionId, new ArrayList<>());
    }

    @Test
    void testFindMisappliedPayment() {
        String transactionId = "txn123";
        List<String> allowedTblSources = List.of("ORIGINAL", "REPORTING");
        ArchivedMisappliedPayment map1 = mock(ArchivedMisappliedPayment.class);
        ArchivedMisappliedPayment map2 = mock(ArchivedMisappliedPayment.class);
        List<ArchivedMisappliedPayment> expected = List.of(map1, map2);

        when(store.fetchArchivedMisappliedPayments(transactionId, allowedTblSources)).thenReturn(expected);

        List<ArchivedMisappliedPayment> result = store.fetchArchivedMisappliedPayments(transactionId, allowedTblSources);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(map1));
        assertTrue(result.contains(map2));
        verify(store, times(1)).fetchArchivedMisappliedPayments(transactionId, allowedTblSources);
    }

    @Test
    void testFindMisappliedPayment_transIdNotFound() {
        String transactionId = "invalidTransId";
        List<ArchivedMisappliedPayment> expected = new ArrayList<>();
        List<String> allowedTblSources = List.of("ORIGINAL", "REPORTING");

        when(store.fetchArchivedMisappliedPayments(transactionId, allowedTblSources)).thenReturn(expected);

        List<ArchivedMisappliedPayment> result = store.fetchArchivedMisappliedPayments(transactionId, allowedTblSources);
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(store, times(1)).fetchArchivedMisappliedPayments(transactionId, allowedTblSources);
    }

    void testFindChargebacks() {
        String transactionId = "txn123";
        ArchivedChargeback chargeback1 = mock(ArchivedChargeback.class);
        ArchivedChargeback chargeback2 = mock(ArchivedChargeback.class);
        List<ArchivedChargeback> expected = List.of(chargeback1, chargeback2);

        when(store.fetchArchivedChargebacks(transactionId, new ArrayList<>())).thenReturn(expected);

        List<ArchivedChargeback> result = store.fetchArchivedChargebacks(transactionId,new ArrayList<>());
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(chargeback1));
        assertTrue(result.contains(chargeback2));
        verify(store, times(1)).fetchArchivedChargebacks(transactionId,new ArrayList<>());
    }

    @Test
    void testFindChargebacks_transIdNotFound() {
        String transactionId = "invalidTransId";
        List<ArchivedChargeback> expected = new ArrayList<>();

        when(store.fetchArchivedChargebacks(transactionId, new ArrayList<>())).thenReturn(expected);

        List<ArchivedChargeback> result = store.fetchArchivedChargebacks(transactionId, new ArrayList<>());
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(store, times(1)).fetchArchivedChargebacks(transactionId , new ArrayList<>());
    }

    @Test
    void testFindRefundTransactionLogs() {
        String transactionId = "txn123";
        ArchivedRefundLog log1 = mock(ArchivedRefundLog.class);
        ArchivedRefundLog log2 = mock(ArchivedRefundLog.class);
        List<String> allowedTblSources = Arrays.asList("ORIGINAL", "REPORTING");
        List<ArchivedRefundLog> expected = List.of(log1, log2);

        when(store.findRefundLogsForTransaction(transactionId, allowedTblSources)).thenReturn(expected);

        List<ArchivedRefundLog> result = store.findRefundLogsForTransaction(transactionId, allowedTblSources);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(log1));
        assertTrue(result.contains(log2));
        verify(store, times(1)).findRefundLogsForTransaction(transactionId, allowedTblSources);
    }

}
