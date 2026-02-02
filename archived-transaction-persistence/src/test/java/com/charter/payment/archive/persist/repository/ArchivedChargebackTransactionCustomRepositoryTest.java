package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.views.ArchivedChargeback;
import com.charter.payment.archive.persist.repository.impl.ArchivedChargebackTransactionCustomRepositoryImpl;
import jakarta.persistence.EntityManager;
import jakarta.persistence.StoredProcedureQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import java.util.List;


import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ArchivedChargebackTransactionCustomRepositoryTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private StoredProcedureQuery storedProcedureQuery;

    @InjectMocks
    private ArchivedChargebackTransactionCustomRepositoryImpl repository;

    private ArchivedChargeback mockChargeback1;
    private ArchivedChargeback mockChargeback2;
    private static final String TRANSACTION_ID = "TEST123";

    @BeforeEach
    void setUp() {
        // Initialize test data
        mockChargeback1 = createMockChargeback(1L, "TEST123", "PENDING", new BigDecimal("100.00"));
        mockChargeback2 = createMockChargeback(2L, "TEST123", "COMPLETED", new BigDecimal("200.00"));
    }

    @Test
    void fetchChargebackTransactions_Success() {
        // Arrange
        List<ArchivedChargeback> expectedResults = Arrays.asList(mockChargeback1, mockChargeback2);
        ArrayList<String> tblSource = new ArrayList<>();
        tblSource.add("ORIGINAL");
        when(entityManager.createNamedStoredProcedureQuery("SP_GET_CHARGEBACK_TXN_DATA"))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.setParameter("in_tbl_source", String.join(",", tblSource))).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.setParameter("in_trans_id", TRANSACTION_ID)).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.execute()).thenReturn(true);
        when(storedProcedureQuery.getResultList()).thenReturn(expectedResults);

        // Act
        List<ArchivedChargeback> actualResults = repository.fetchChargebackTransactions(TRANSACTION_ID,tblSource);

        // Assert
        assertNotNull(actualResults);
        assertEquals(2, actualResults.size());
        assertEquals(mockChargeback1.getId(), actualResults.get(0).getId());
        assertEquals(mockChargeback2.getId(), actualResults.get(1).getId());

        // Verify interactions
        verify(entityManager).createNamedStoredProcedureQuery("SP_GET_CHARGEBACK_TXN_DATA");
        verify(storedProcedureQuery).setParameter("in_tbl_source", String.join(",", tblSource));
        verify(storedProcedureQuery).setParameter("in_trans_id", TRANSACTION_ID);
        verify(storedProcedureQuery).execute();
        verify(storedProcedureQuery).getResultList();
    }

    @Test
    void fetchChargebackTransactions_NoResults() {
        // Arrange
        ArrayList<String> tblSource = new ArrayList<>();
        tblSource.add("ORIGINAL");
        when(entityManager.createNamedStoredProcedureQuery("SP_GET_CHARGEBACK_TXN_DATA"))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.setParameter("in_tbl_source", null)).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.setParameter("in_trans_id", TRANSACTION_ID)).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.execute()).thenReturn(false);

        // Act
        List<ArchivedChargeback> actualResults = repository.fetchChargebackTransactions(TRANSACTION_ID,null);

        // Verify interactions

        verify(entityManager).createNamedStoredProcedureQuery("SP_GET_CHARGEBACK_TXN_DATA");
        verify(storedProcedureQuery).setParameter("in_tbl_source", null);
        verify(storedProcedureQuery).setParameter("in_trans_id", TRANSACTION_ID);
        verify(storedProcedureQuery).execute();
    }

    @Test
    void fetchChargebackTransactions_EmptyResults() {
        // Arrange
        ArrayList<String> tblSource = new ArrayList<>();
        tblSource.add("ORIGINAL");
        when(entityManager.createNamedStoredProcedureQuery("SP_GET_CHARGEBACK_TXN_DATA"))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.setParameter("in_tbl_source",  String.join(",", tblSource))).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.setParameter("in_trans_id", TRANSACTION_ID)).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.execute()).thenReturn(true);
        when(storedProcedureQuery.getResultList()).thenReturn(Collections.emptyList());

        // Act
        List<ArchivedChargeback> actualResults = repository.fetchChargebackTransactions(TRANSACTION_ID,tblSource);

        // Assert
        assertNotNull(actualResults);
        assertTrue(actualResults.isEmpty());

        // Verify interactions
        verify(entityManager).createNamedStoredProcedureQuery("SP_GET_CHARGEBACK_TXN_DATA");
        verify(storedProcedureQuery).setParameter("in_tbl_source", String.join(",", tblSource));
        verify(storedProcedureQuery).setParameter("in_trans_id", TRANSACTION_ID);
        verify(storedProcedureQuery).execute();
        verify(storedProcedureQuery).getResultList();
    }

    @Test
    void fetchChargebackTransactions_ThrowsException() {
        // Arrange
        ArrayList<String> tblSource = new ArrayList<>();
        tblSource.add("ORIGINAL");
        when(entityManager.createNamedStoredProcedureQuery("SP_GET_CHARGEBACK_TXN_DATA"))
                .thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.setParameter("in_tbl_source", String.join(",", tblSource))).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.setParameter("in_trans_id", TRANSACTION_ID)).thenReturn(storedProcedureQuery);
        when(storedProcedureQuery.execute()).thenThrow(new RuntimeException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            repository.fetchChargebackTransactions(TRANSACTION_ID,tblSource);
        });
        // Verify interactions
        verify(entityManager).createNamedStoredProcedureQuery("SP_GET_CHARGEBACK_TXN_DATA");
        verify(storedProcedureQuery).setParameter("in_tbl_source", String.join(",", tblSource));
        verify(storedProcedureQuery).setParameter("in_trans_id", TRANSACTION_ID);
        verify(storedProcedureQuery).execute();
        verify(storedProcedureQuery, never()).getResultList();
    }

    private ArchivedChargeback createMockChargeback(Long id, String transId, String status, BigDecimal amount) {
        ArchivedChargeback chargeback = new ArchivedChargeback();
        chargeback.setId(id);
        chargeback.setTransactionId(transId);
        chargeback.setStatus(status);
        chargeback.setAmount(amount);
        chargeback.setChargebackEventType("ACTIVE");
        return chargeback;
    }
}
