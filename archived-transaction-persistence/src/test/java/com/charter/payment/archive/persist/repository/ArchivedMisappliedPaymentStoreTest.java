package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedPayment;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;
import com.charter.payment.archive.persist.repository.impl.ArchivedMisappliedPaymentStoreImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.StoredProcedureQuery;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ArchivedMisappliedPaymentStoreTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @Mock
    private StoredProcedureQuery storedProcquery;

    @InjectMocks
    private ArchivedMisappliedPaymentStoreImpl store;

    private ArchivedMisappliedTask testTask;
    private ArchivedMisappliedPayment testPayment;

    @Before
    public void setUp() {
        testTask = new ArchivedMisappliedTask();
        testTask.setOriginalDepositTransId("TEST123");
        
        testPayment = new ArchivedMisappliedPayment();
        testPayment.setTransactionId("TEST123");
    }

    @Test
    public void testFetchMisappliedPaymentsTasks_withStatusesAndUserId_returnsTasks() {
        // Given
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.PENDING);
        String userId = "user123";
        List<ArchivedMisappliedTask> expectedTasks = Arrays.asList(testTask);
        
        when(entityManager.createNativeQuery(anyString(), any(Class.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedTasks);

        // When
        List<ArchivedMisappliedTask> result = store.fetchMisappliedPaymentsTasks(statuses, userId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(query).setParameter("status", Arrays.asList("PENDING"));
        verify(query).setParameter("userId", userId);
    }

    @Test
    public void testFetchMisappliedPaymentsTasks_withNullUserId_doesNotSetUserIdParameter() {
        // Given
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.PENDING);
        
        when(entityManager.createNativeQuery(anyString(), any(Class.class))).thenReturn(query);
        when(query.getResultList()).thenReturn(Arrays.asList());

        // When
        List<ArchivedMisappliedTask> result = store.fetchMisappliedPaymentsTasks(statuses, null);

        // Then
        assertThat(result).isNotNull();
        verify(query).setParameter("status", Arrays.asList("PENDING"));
    }

    @Test
    public void testFetchArchivedMisappliedPaymentsById_withTransactionId_returnsPayments() {
        // Given
        String transactionId = "TEST123";
        List<String> allowedTblSources = Arrays.asList("ORIGINAL", "REPORTING");
        List<ArchivedMisappliedPayment> expectedPayments = Arrays.asList(testPayment);
        
        when(entityManager.createNamedStoredProcedureQuery(anyString())).thenReturn(storedProcquery);
        when(query.getResultList()).thenReturn(expectedPayments);

        // When
        List<ArchivedMisappliedPayment> result = store.fetchArchivedMisappliedPaymentsById(transactionId, allowedTblSources);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTransactionId()).isEqualTo("TEST123");
        verify(query).setParameter("transId", transactionId);
    }

    @Test
    public void testFetchArchivedMisappliedPaymentsById_withTransactionId_transIdNotFound() {
        // Given
        String transactionId = "TEST12345";
        List<String> allowedTblSources = Arrays.asList("ORIGINAL", "REPORTING");
        List<ArchivedMisappliedPayment> emptyList = new ArrayList();

        when(entityManager.createNamedStoredProcedureQuery(anyString())).thenReturn(storedProcquery);
        when(query.getResultList()).thenReturn(emptyList);

        // When
        List<ArchivedMisappliedPayment> result = store.fetchArchivedMisappliedPaymentsById(transactionId, allowedTblSources);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(0);
        verify(query).setParameter("transId", transactionId);
    }
}