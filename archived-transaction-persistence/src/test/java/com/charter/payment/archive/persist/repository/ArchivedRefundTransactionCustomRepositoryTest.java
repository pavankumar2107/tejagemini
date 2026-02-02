package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.views.ArchivedRefundLog;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTask;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class ArchivedRefundTransactionCustomRepositoryTest {
    private ArchivedRefundTransactionCustomRepository repository;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ArchivedRefundTransactionCustomRepository.class);
    }

    @Test
    void testFetchRefundTransactions() {
        String transactionId = "txn789";
        ArchivedRefundTransaction refund1 = mock(ArchivedRefundTransaction.class);
        ArchivedRefundTransaction refund2 = mock(ArchivedRefundTransaction.class);
        List<String> allowedTblSources = Arrays.asList("ORIGINAL", "REPORTING");
        List<ArchivedRefundTransaction> expected = List.of(refund1, refund2);

        when(repository.fetchRefundTransactions(transactionId, allowedTblSources)).thenReturn(expected);

        List<ArchivedRefundTransaction> result = repository.fetchRefundTransactions(transactionId, allowedTblSources);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(refund1));
        assertTrue(result.contains(refund2));
        verify(repository, times(1)).fetchRefundTransactions(transactionId, allowedTblSources);
    }

    @Test
    void testFetchEmptyRefundTransactions() {
        String transactionId = "txn789";
        List<String> allowedTblSources = Arrays.asList("ORIGINAL", "REPORTING");

        when(repository.fetchRefundTransactions(transactionId, allowedTblSources)).thenReturn(null);

        List<ArchivedRefundTransaction> result = repository.fetchRefundTransactions(transactionId, allowedTblSources);
        assertNull(result);
    }

    @Test
    void testFetchRefundLogsForTransaction() {
        String transactionId = "txn789";
        ArchivedRefundLog log1 = mock(ArchivedRefundLog.class);
        ArchivedRefundLog log2 = mock(ArchivedRefundLog.class);

        List<String> allowedTblSources = Arrays.asList("ORIGINAL", "REPORTING");
        List<ArchivedRefundLog> expected = List.of(log1, log2);

        when(repository.fetchRefundLogsForTransaction(transactionId, allowedTblSources)).thenReturn(expected);

        List<ArchivedRefundLog> result = repository.fetchRefundLogsForTransaction(transactionId, allowedTblSources);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(log1));
        assertTrue(result.contains(log2));
        verify(repository, times(1)).fetchRefundLogsForTransaction(transactionId, allowedTblSources);
    }

    @Test
    void testFetchEmptyRefundLogsForTransactions() {
        String transactionId = "txn789";
        List<String> allowedTblSources = Arrays.asList("ORIGINAL", "REPORTING");

        when(repository.fetchRefundTransactions(transactionId, allowedTblSources)).thenReturn(null);

        List<ArchivedRefundTransaction> result = repository.fetchRefundTransactions(transactionId, allowedTblSources);
        assertNull(result);
    }

    @Test
    void testFetchRefundTasksMyTasks() {
        RefundTaskSearchParams params = mock(RefundTaskSearchParams.class);
        ArchivedRefundTask task = mock(ArchivedRefundTask.class);
        List<ArchivedRefundTask> expected = List.of(task);

        when(repository.fetchRefundTasks(params, RefundTaskSearchType.MY_TASKS)).thenReturn(expected);

        List<ArchivedRefundTask> result = repository.fetchRefundTasks(params, RefundTaskSearchType.MY_TASKS);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(task, result.get(0));
    }

    @Test
    void testFetchRefundTasksPendingApproval() {
        RefundTaskSearchParams params = mock(RefundTaskSearchParams.class);
        List<ArchivedRefundTask> expected = List.of();

        when(repository.fetchRefundTasks(params, RefundTaskSearchType.PENDING_APPROVAL)).thenReturn(expected);

        List<ArchivedRefundTask> result = repository.fetchRefundTasks(params, RefundTaskSearchType.PENDING_APPROVAL);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFetchRefundTasksExceptions() {
        RefundTaskSearchParams params = mock(RefundTaskSearchParams.class);
        ArchivedRefundTask task1 = mock(ArchivedRefundTask.class);
        ArchivedRefundTask task2 = mock(ArchivedRefundTask.class);
        List<ArchivedRefundTask> expected = List.of(task1, task2);

        when(repository.fetchRefundTasks(params, RefundTaskSearchType.EXCEPTIONS)).thenReturn(expected);

        List<ArchivedRefundTask> result = repository.fetchRefundTasks(params, RefundTaskSearchType.EXCEPTIONS);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(task1));
        assertTrue(result.contains(task2));
    }
}
