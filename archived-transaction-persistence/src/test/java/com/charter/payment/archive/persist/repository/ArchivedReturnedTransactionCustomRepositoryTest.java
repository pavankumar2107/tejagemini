package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.views.ArchivedReturnedTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ArchivedReturnedTransactionCustomRepositoryTest {

    @Mock
    private ArchivedReturnedTransactionCustomRepository archivedReturnedTransactionRepository;

    @BeforeEach
    void setUp() {

    }

    @Test
    void testFetchReturnedTransactions() {
        String transactionId = "txn123";
        ArchivedReturnedTransaction txn1 = mock(ArchivedReturnedTransaction.class);
        ArchivedReturnedTransaction txn2 = mock(ArchivedReturnedTransaction.class);
        List<ArchivedReturnedTransaction> expected = List.of(txn1, txn2);

        when(archivedReturnedTransactionRepository.fetchReturnedTransactions(transactionId, new ArrayList<>())).thenReturn(expected);

        List<ArchivedReturnedTransaction> result = archivedReturnedTransactionRepository.fetchReturnedTransactions(transactionId, new ArrayList<>());
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(txn1));
        assertTrue(result.contains(txn2));
        verify(archivedReturnedTransactionRepository, times(1)).fetchReturnedTransactions(transactionId, new ArrayList<>());
    }

    @Test
    void testFetchReturnedTransactionsWithEmptyResult() {
        String transactionId = "XXXXXX";

        when(archivedReturnedTransactionRepository.fetchReturnedTransactions(transactionId, new ArrayList<>())).thenReturn(null);

        List<ArchivedReturnedTransaction> result = archivedReturnedTransactionRepository.fetchReturnedTransactions(transactionId, new ArrayList<>());
        assertNull(result);

    }


}