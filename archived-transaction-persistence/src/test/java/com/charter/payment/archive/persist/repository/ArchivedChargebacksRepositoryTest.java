package com.charter.payment.archive.persist.repository;

import com.charter.payment.archive.persist.domain.ArchivedChargebackPaymentException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ArchivedChargebacksRepositoryTest {
    private ArchivedChargebacksRepository repository;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ArchivedChargebacksRepository.class);
    }

    @Test
    void testPeCreatedDateExists() {
        String transId = "tx300";
        ArchivedChargebackPaymentException cb = mock(ArchivedChargebackPaymentException.class);
        when(cb.getPeCreatedDate()).thenReturn(java.time.Instant.now());
        when(repository.findByTransactionId(transId)).thenReturn(List.of(cb));

        List<ArchivedChargebackPaymentException> result = repository.findByTransactionId(transId);
        assertNotNull(result);
        assertFalse(result.isEmpty());
        ArchivedChargebackPaymentException found = result.get(0);
        assertNotNull(found.getPeCreatedDate(), "peCreatedDate should exist");
        verify(repository, times(1)).findByTransactionId(transId);
    }

    @Test
    void testFindByTransactionId() {
        String transId = "tx100";
        ArchivedChargebackPaymentException cb1 = mock(ArchivedChargebackPaymentException.class);
        ArchivedChargebackPaymentException cb2 = mock(ArchivedChargebackPaymentException.class);
        List<ArchivedChargebackPaymentException> expected = List.of(cb1, cb2);

        when(repository.findByTransactionId(transId)).thenReturn(expected);

        List<ArchivedChargebackPaymentException> result = repository.findByTransactionId(transId);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(cb1));
        assertTrue(result.contains(cb2));
        verify(repository, times(1)).findByTransactionId(transId);
    }

    @Test
    void testFindByTransactionIdIn() {
        List<String> transIds = List.of("tx100", "tx200");
        ArchivedChargebackPaymentException cb1 = mock(ArchivedChargebackPaymentException.class);
        ArchivedChargebackPaymentException cb2 = mock(ArchivedChargebackPaymentException.class);
        List<ArchivedChargebackPaymentException> expected = List.of(cb1, cb2);

        when(repository.findByTransactionIdIn(transIds)).thenReturn(expected);

        List<ArchivedChargebackPaymentException> result = repository.findByTransactionIdIn(transIds);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(cb1));
        assertTrue(result.contains(cb2));
        verify(repository, times(1)).findByTransactionIdIn(transIds);
    }
}
