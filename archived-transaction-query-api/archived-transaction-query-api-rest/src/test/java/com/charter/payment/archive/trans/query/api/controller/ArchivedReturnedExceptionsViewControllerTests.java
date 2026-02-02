package com.charter.payment.archive.trans.query.api.controller;

import com.charter.payment.archive.persist.domain.views.ArchivedReturnedTransaction;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ReturnRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapper;
import com.charter.payment.common.exception.SystemException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ArchivedReturnedExceptionsViewControllerTests {

    @InjectMocks
    ArchivedReturnedExceptionsViewController controller;

    @Mock
    ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps;

    @Mock
    ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper;

    @Mock
    ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;

    @Test
    public void testRetrieveRefundsForOriginalTransactionId() throws SystemException {
        String transactionId = "O447229";
        
        ArchivedReturnedTransaction returnedTransaction = new ArchivedReturnedTransaction();
        List<ArchivedReturnedTransaction> returns = Arrays.asList(returnedTransaction);
        
        ReturnRecordResource returnResource = new ReturnRecordResource();
        returnResource.setReturnId(transactionId);
        List<ReturnRecordResource> expectedResources = Arrays.asList(returnResource);

        when(archivedTransactionViewQueryOps.retrieveReturnsForTransaction(transactionId)).thenReturn(returns);
        when(archivedPaymentExceptionsViewMapper.mapArchivedReturnPaymentExceptionviewListToReturnRecordResourceList(returns)).thenReturn(expectedResources);

        List<ReturnRecordResource> result = controller.retrieveRefundsForOriginalTransactionId(transactionId);

        assertEquals(expectedResources, result);
    }

    @Test
    public void testRetrieveRefundsForOriginalTransactionIdMappingException() throws SystemException {
        String transactionId = "O447229";
        
        ArchivedReturnedTransaction returnedTransaction = new ArchivedReturnedTransaction();
        List<ArchivedReturnedTransaction> returns = Arrays.asList(returnedTransaction);
        
        RuntimeException mappingException = new RuntimeException("Mapping error");
        SystemException systemException = new SystemException("System error", "ErrorId123", false);

        when(archivedTransactionViewQueryOps.retrieveReturnsForTransaction(transactionId)).thenReturn(returns);
        when(archivedPaymentExceptionsViewMapper.mapArchivedReturnPaymentExceptionviewListToReturnRecordResourceList(returns)).thenThrow(mappingException);
        when(falloutAndAlertingHandler.handleArchivedReturnPaymentExceptionsViewDTRMappingError(any(), any())).thenReturn(systemException);

        assertThrows(SystemException.class, () -> controller.retrieveRefundsForOriginalTransactionId(transactionId));
    }

    @Test
    public void testRetrieveRefundsForOriginalTransactionIdSystemException() throws SystemException {
        String transactionId = "O447229";

        ArchivedReturnedTransaction returnedTransaction = new ArchivedReturnedTransaction();
        List<ArchivedReturnedTransaction> returns = Arrays.asList(returnedTransaction);

        SystemException systemException = new SystemException("System error", "ErrorId123", false);

        when(archivedTransactionViewQueryOps.retrieveReturnsForTransaction(transactionId)).thenThrow(systemException);
        assertThrows(SystemException.class, () -> controller.retrieveRefundsForOriginalTransactionId(transactionId));
    }
}