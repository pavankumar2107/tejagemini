package com.charter.payment.archive.trans.query.api.controller;

import com.charter.payment.archive.persist.domain.views.ArchivedRefundLog;
import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTask;
import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchParams;
import com.charter.payment.archive.persist.resource.search.RefundTaskSearchType;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.RefundRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.RequestLogTypeResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapper;
import com.charter.payment.common.exception.SystemException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ArchivedRefundsExceptionsViewControllerTests {

    @InjectMocks
    ArchivedRefundsExceptionsViewController controller;

    @Mock
    ArchivedTransactionViewQueryOps archivedTransactionViewQueryOps;

    @Mock
    ArchivedPaymentExceptionsViewMapper archivedPaymentExceptionsViewMapper;

    @Mock
    ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;

    ArchivedRefundTask refundTask;
    RefundTasksResource refundTaskResource;

    @BeforeEach
    public void setup(){
        refundTask = new ArchivedRefundTask();
        refundTask.setSpsTblSource("ORIGINAL");
        refundTask.setSpectrumCoreDivisionId("CHTR.8345");
        refundTask.setBillingAccountNumber("8345780110575150");
        refundTask.setOriginalDepositTransId("O566115");
        refundTask.setDepositAmount(new BigDecimal(1900));
        refundTask.setAmount(new BigDecimal(1200));

        refundTaskResource = new RefundTasksResource();
        refundTaskResource.setDepositAmount(refundTask.getDepositAmount());
        refundTaskResource.setAmount(refundTask.getAmount());
        refundTaskResource.setOriginalDepositTransId(refundTask.getOriginalDepositTransId());
        refundTaskResource.setSpectrumCoreDivisionId(refundTask.getSpectrumCoreDivisionId());
        refundTaskResource.setBillingAccountNumber(refundTask.getBillingAccountNumber());
        refundTaskResource.setSpsTblSource(refundTask.getSpsTblSource());
    }


    @Test
    public void testRetrieveRefundsForOriginalTransactionId() throws SystemException {
        String transactionId = "O406917";
        
        ArchivedRefundTransaction refundTransaction = new ArchivedRefundTransaction();
        List<ArchivedRefundTransaction> refunds = Arrays.asList(refundTransaction);
        
        RefundRequestResource refundResource = new RefundRequestResource();
        refundResource.setRefundRequestId(transactionId);
        List<RefundRequestResource> expectedResources = Arrays.asList(refundResource);

        ArchivedRefundLog log1 = new ArchivedRefundLog();
        log1.setLogType(RequestLogTypeResource.APPROVAL_ACCEPTED.getValue());
        log1.setRequestLogId("RL1234");

        ArchivedRefundLog log2 = new ArchivedRefundLog();
        log2.setLogType(RequestLogTypeResource.APPROVAL_ACCEPTED.getValue());
        log2.setRequestLogId("RL1234");

        List<ArchivedRefundLog> logs = Arrays.asList(log1, log2);


        when(archivedTransactionViewQueryOps.retrieveRefundsForTransaction(eq(transactionId))).thenReturn(refunds);
        when(archivedTransactionViewQueryOps.retrieveRefundLogsForTransaction(eq(transactionId))).thenReturn(logs);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundPaymentExceptionViewListToRefundRequestResourceList(eq(refunds))).thenReturn(expectedResources);

        List<RefundRequestResource> result = controller.retrieveRefundsForOriginalTransactionId(transactionId);

        assertNotNull(result);
        assertEquals(expectedResources, result);
        assertEquals(1, result.size());
        assertEquals(transactionId, result.get(0).getRefundRequestId());

        verify(archivedTransactionViewQueryOps, times(1)).retrieveRefundsForTransaction(transactionId);
        verify(archivedPaymentExceptionsViewMapper, times(1)).mapArchivedRefundPaymentExceptionViewListToRefundRequestResourceList(refunds);
    }

    @Test
    public void testRetrieveRefundsForOriginalTransactionIdMappingException() throws SystemException {
        String transactionId = "O406917";
        
        ArchivedRefundTransaction refundTransaction = new ArchivedRefundTransaction();
        List<ArchivedRefundTransaction> refunds = Arrays.asList(refundTransaction);
        
        RuntimeException mappingException = new RuntimeException("Mapping error");
        SystemException systemException = new SystemException("System error", "ErrorId123", false);

        when(archivedTransactionViewQueryOps.retrieveRefundsForTransaction(eq(transactionId))).thenReturn(refunds);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundPaymentExceptionViewListToRefundRequestResourceList(eq(refunds))).thenThrow(mappingException);
        when(falloutAndAlertingHandler.handleArchivedRefundPaymentExceptionsViewDTRMappingError(eq(refunds), eq(mappingException))).thenReturn(systemException);

        SystemException thrown = assertThrows(SystemException.class, () -> controller.retrieveRefundsForOriginalTransactionId(transactionId));

        assertEquals(systemException.getMessage(), thrown.getMessage());

        verify(archivedTransactionViewQueryOps, times(1)).retrieveRefundsForTransaction(transactionId);
        verify(archivedPaymentExceptionsViewMapper, times(1)).mapArchivedRefundPaymentExceptionViewListToRefundRequestResourceList(refunds);
        verify(falloutAndAlertingHandler, times(1)).handleArchivedRefundPaymentExceptionsViewDTRMappingError(refunds, mappingException);
    }

    @Test
    public void testRetrieveRefundsForOriginalTransactionIdSystemException() throws SystemException {
        String transactionId = "O406917";
        SystemException systemException = new SystemException("Database error", "ErrorId123", false);

        when(archivedTransactionViewQueryOps.retrieveRefundsForTransaction(eq(transactionId))).thenThrow(systemException);

        SystemException thrown = assertThrows(SystemException.class, () -> controller.retrieveRefundsForOriginalTransactionId(transactionId));

        assertEquals(systemException.getMessage(), thrown.getMessage());

        verify(archivedTransactionViewQueryOps, times(1)).retrieveRefundsForTransaction(transactionId);
        verifyNoInteractions(archivedPaymentExceptionsViewMapper);
        verifyNoInteractions(falloutAndAlertingHandler);
    }

    @Test
    public void testRetrieveRefundsForOriginalTransactionIdEmptyResult() throws SystemException {
        String transactionId = "O406917";
        List<ArchivedRefundTransaction> emptyRefunds = Collections.emptyList();
        List<RefundRequestResource> emptyResources = Collections.emptyList();

        when(archivedTransactionViewQueryOps.retrieveRefundsForTransaction(eq(transactionId))).thenReturn(emptyRefunds);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundPaymentExceptionViewListToRefundRequestResourceList(eq(emptyRefunds))).thenReturn(emptyResources);

        List<RefundRequestResource> result = controller.retrieveRefundsForOriginalTransactionId(transactionId);

        assertNotNull(result);
        assertEquals(0, result.size());

        verify(archivedTransactionViewQueryOps, times(1)).retrieveRefundsForTransaction(transactionId);
        verify(archivedPaymentExceptionsViewMapper, times(1)).mapArchivedRefundPaymentExceptionViewListToRefundRequestResourceList(emptyRefunds);
    }

    @Test
    public void testFetchRefundTasksByUserId() {
        String userId = "testUser";
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.PENDING);

        List<ArchivedRefundTask> refundTasks = Arrays.asList(refundTask);
        List<RefundTasksResource> taskResources = Arrays.asList(refundTaskResource);
        List<RefundTasksResource> consolidatedResources = Arrays.asList(refundTaskResource);

        when(archivedTransactionViewQueryOps.fetchArchivedRefundTasks(any(RefundTaskSearchParams.class), any(RefundTaskSearchType.class))).thenReturn(refundTasks);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(refundTasks)).thenReturn(taskResources);
        when(archivedTransactionViewQueryOps.consolidateRefundTasks(taskResources)).thenReturn(consolidatedResources);

        List<RefundTasksResource> result = controller.fetchRefundTasksByUserId(userId, statuses);

        assertEquals(consolidatedResources, result);
    }

    @Test
    public void testFetchRefundTasksByUserIdMappingException() throws SystemException{
        String userId = "testUser";
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.PENDING);

        List<ArchivedRefundTask> refundTasks = Arrays.asList(refundTask);

        RuntimeException mappingException = new RuntimeException("Mapping error");
        SystemException systemException = new SystemException("System error", "ErrorId123", false);

        when(archivedTransactionViewQueryOps.fetchArchivedRefundTasks(any(RefundTaskSearchParams.class), any(RefundTaskSearchType.class))).thenReturn(refundTasks);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(refundTasks)).thenThrow(mappingException);
        when(falloutAndAlertingHandler.handleFetchArchivedRefundMyTasksError(any(), any())).thenReturn(systemException);

        assertThrows(SystemException.class, () -> controller.fetchRefundTasksByUserId(userId, statuses));
    }

    @Test
    public void testFetchRefundTasksByUserIdEmptyResults() {
        String userId = "testUser";
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.PENDING);

        List<ArchivedRefundTask> emptyTasks = Collections.emptyList();
        List<RefundTasksResource> emptyResources = Collections.emptyList();

        when(archivedTransactionViewQueryOps.fetchArchivedRefundTasks(any(RefundTaskSearchParams.class), any(RefundTaskSearchType.class))).thenReturn(emptyTasks);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(emptyTasks)).thenReturn(emptyResources);
        when(archivedTransactionViewQueryOps.consolidateRefundTasks(emptyResources)).thenReturn(emptyResources);

        List<RefundTasksResource> result = controller.fetchRefundTasksByUserId(userId, statuses);

        assertEquals(emptyResources, result);
    }

    @Test
    public void testFetchRefundTasksByStatus() {
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.PENDING);
        List<PaymentExceptionStatus> reversalStatuses = Arrays.asList(PaymentExceptionStatus.APPROVED);
        List<String> spcDivisionNumbers = Arrays.asList("123");
        boolean invert = false;

        List<ArchivedRefundTask> refundTasks = Arrays.asList(refundTask);
        List<RefundTasksResource> taskResources = Arrays.asList(refundTaskResource);
        List<RefundTasksResource> consolidatedResources = Arrays.asList(refundTaskResource);

        when(archivedTransactionViewQueryOps.fetchArchivedRefundTasks(any(RefundTaskSearchParams.class), any(RefundTaskSearchType.class))).thenReturn(refundTasks);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(refundTasks)).thenReturn(taskResources);
        when(archivedTransactionViewQueryOps.consolidateRefundTasks(taskResources)).thenReturn(consolidatedResources);

        List<RefundTasksResource> result = controller.fetchRefundTasksByStatus(statuses, reversalStatuses, spcDivisionNumbers, invert);

        assertEquals(consolidatedResources, result);
    }

    @Test
    public void testFetchRefundTasksByStatusMappingException() {
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.PENDING);
        List<ArchivedRefundTask> refundTasks = Arrays.asList(refundTask);

        RuntimeException mappingException = new RuntimeException("Mapping error");
        SystemException systemException = new SystemException("System error", "ErrorId123", false);

        when(archivedTransactionViewQueryOps.fetchArchivedRefundTasks(any(RefundTaskSearchParams.class), any(RefundTaskSearchType.class))).thenReturn(refundTasks);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(refundTasks)).thenThrow(mappingException);
        when(falloutAndAlertingHandler.handleFetchArchivedRefundPendingApprovalsError(any(), any())).thenReturn(systemException);

        assertThrows(SystemException.class, () -> controller.fetchRefundTasksByStatus(statuses, null, null, false));
    }

    @Test
    public void testFetchRefundTasksByStatusEmptyResults() {
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.PENDING);

        List<ArchivedRefundTask> emptyTasks = Collections.emptyList();
        List<RefundTasksResource> emptyResources = Collections.emptyList();

        when(archivedTransactionViewQueryOps.fetchArchivedRefundTasks(any(RefundTaskSearchParams.class), any(RefundTaskSearchType.class))).thenReturn(emptyTasks);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(emptyTasks)).thenReturn(emptyResources);
        when(archivedTransactionViewQueryOps.consolidateRefundTasks(emptyResources)).thenReturn(emptyResources);

        List<RefundTasksResource> result = controller.fetchRefundTasksByStatus(statuses, null, null, false);

        assertEquals(emptyResources, result);
    }

    @Test
    public void testFetchRefundTasksByExceptionStatus() {
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.EXCEPTION);
        List<String> spcDivisionNumbers = Arrays.asList("123");
        boolean invert = false;
        Boolean resolved = true;
        Boolean handledExternally = false;

        List<ArchivedRefundTask> refundTasks = Arrays.asList(refundTask);
        List<RefundTasksResource> taskResources = Arrays.asList(refundTaskResource);
        List<RefundTasksResource> consolidatedResources = Arrays.asList(refundTaskResource);

        when(archivedTransactionViewQueryOps.fetchArchivedRefundTasks(any(RefundTaskSearchParams.class), any(RefundTaskSearchType.class))).thenReturn(refundTasks);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(refundTasks)).thenReturn(taskResources);
        when(archivedTransactionViewQueryOps.consolidateRefundTasks(taskResources)).thenReturn(consolidatedResources);

        List<RefundTasksResource> result = controller.fetchRefundTasksByExceptionStatus(statuses, spcDivisionNumbers, invert, resolved, handledExternally);

        assertEquals(consolidatedResources, result);
    }

    @Test
    public void testFetchRefundTasksByExceptionStatusMappingException() {
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.EXCEPTION);

        List<ArchivedRefundTask> refundTasks = Arrays.asList(refundTask);

        RuntimeException mappingException = new RuntimeException("Mapping error");
        SystemException systemException = new SystemException("System error", "ErrorId123", false);

        when(archivedTransactionViewQueryOps.fetchArchivedRefundTasks(any(RefundTaskSearchParams.class), any(RefundTaskSearchType.class))).thenReturn(refundTasks);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(refundTasks)).thenThrow(mappingException);
        when(falloutAndAlertingHandler.handleFetchArchivedRefundExceptionsError(any(), any())).thenReturn(systemException);

        assertThrows(SystemException.class, () -> controller.fetchRefundTasksByExceptionStatus(null, null, false, null, null));
    }

    @Test
    public void testFetchRefundTasksByExceptionStatusEmptyResults() {
        List<PaymentExceptionStatus> statuses = Arrays.asList(PaymentExceptionStatus.EXCEPTION);

        List<ArchivedRefundTask> emptyTasks = Collections.emptyList();
        List<RefundTasksResource> emptyResources = Collections.emptyList();

        when(archivedTransactionViewQueryOps.fetchArchivedRefundTasks(any(RefundTaskSearchParams.class), any(RefundTaskSearchType.class))).thenReturn(emptyTasks);
        when(archivedPaymentExceptionsViewMapper.mapArchivedRefundTaskListToRefundTasksResourceList(emptyTasks)).thenReturn(emptyResources);
        when(archivedTransactionViewQueryOps.consolidateRefundTasks(emptyResources)).thenReturn(emptyResources);

        List<RefundTasksResource> result = controller.fetchRefundTasksByExceptionStatus(statuses, null, false, null, null);

        assertEquals(emptyResources, result);
    }
}