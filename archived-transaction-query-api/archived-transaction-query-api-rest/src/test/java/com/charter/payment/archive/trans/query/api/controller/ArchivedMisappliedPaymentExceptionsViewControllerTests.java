package com.charter.payment.archive.trans.query.api.controller;

import com.charter.payment.archive.persist.domain.ArchivedMisappliedPaymentException;
import com.charter.payment.archive.persist.domain.views.ArchivedChargeback;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedPayment;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOps;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ChargebackRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.MisappliedPaymentRequestResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.PaymentExceptionsStatusResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsMapper;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapper;
import com.charter.payment.common.exception.SystemException;
import org.junit.Before;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

public class ArchivedMisappliedPaymentExceptionsViewControllerTests {
    @InjectMocks
    ArchivedMisappliedPaymentExceptionsController controller;

    @Mock
    ArchivedTransactionViewQueryOps queryOps;

    @Mock
    ArchivedPaymentExceptionsViewMapper mapper;
    @Mock
    ArchivedTransactionQueryControllerFalloutAndAlertingHandler falloutAndAlertingHandler;

    @Before
    public void setUp(){

    }

    @Test
    public void testFetchArchivedMisappliedPayments() throws IOException {

        ArchivedMisappliedPayment archivedMisappliedPayment = new ArchivedMisappliedPayment();

        archivedMisappliedPayment.setAccountNumber("64251001");
        archivedMisappliedPayment.setExceptionId("PE37058");
        archivedMisappliedPayment.setPaymentAllocationId(Long.valueOf("4772829"));
        archivedMisappliedPayment.setAccountNumberSpcDivisionId("NBC.001");
        archivedMisappliedPayment.setAmount(new BigDecimal(-964.84));
        archivedMisappliedPayment.setTicketNumber("37059");
        archivedMisappliedPayment.setTransactionId("O440859");

        MisappliedPaymentRequestResource misappliedPaymentresource = new MisappliedPaymentRequestResource();
        misappliedPaymentresource.setTmsTicketNumber("37059");
        misappliedPaymentresource.setStatus(PaymentExceptionsStatusResource.SUBMITTED);
        misappliedPaymentresource.setExceptionId("PE37058");
        misappliedPaymentresource.setAmount(new BigDecimal(-964.84));

        when(queryOps.fetchArchivedMisappliedPaymentExceptions(any(String.class))).thenReturn(List.of(archivedMisappliedPayment));
        when(mapper.mapArchivedMisappliedPaymentsToMisappliedPaymentRequestResources(any())).thenReturn(List.of(misappliedPaymentresource));

        List<MisappliedPaymentRequestResource> resultList = controller.fetchMisappliedPaymentTransactions("O440859");
        assertThat(String.valueOf(!resultList.isEmpty()),true);
    }

    @Test
    public void testFetchArchivedChargebacks_transIdNotFound() throws IOException {

        List<ArchivedMisappliedPayment> archivedMisappliedPayments = new ArrayList<>();

        List<MisappliedPaymentRequestResource> misappliedPaymentRequestResources = new ArrayList<>();

        when(queryOps.fetchArchivedMisappliedPaymentExceptions(any(String.class))).thenReturn(archivedMisappliedPayments);
        when(mapper.mapArchivedMisappliedPaymentsToMisappliedPaymentRequestResources(any())).thenReturn(misappliedPaymentRequestResources);
        List<MisappliedPaymentRequestResource> misappliedPaymentResults = controller.fetchMisappliedPaymentTransactions("O442443");
        assertThat(String.valueOf(misappliedPaymentResults.isEmpty()), true);
        assertThat(String.valueOf(misappliedPaymentRequestResources.isEmpty()), true);
    }

    @Test
    public void testFetchArchivedChargebacks_mappingError() throws IOException {
        RuntimeException re = new RuntimeException("Error while mapping");
        SystemException se = new SystemException("System exception", "ErrorId", true);

        List<ArchivedMisappliedPayment> archivedMisappliedPayments = new ArrayList<>();


        when(queryOps.fetchArchivedMisappliedPaymentExceptions(any(String.class))).thenReturn(archivedMisappliedPayments);
        when(mapper.mapArchivedMisappliedPaymentsToMisappliedPaymentRequestResources(any())).thenThrow(re);
        when(falloutAndAlertingHandler.handleArchivedMisappliedPaymentDTRMappingError(any(), any())).thenReturn(se);
        assertThrows(SystemException.class, () -> controller.fetchMisappliedPaymentTransactions("O4809"));


        verify(falloutAndAlertingHandler, times(1)).handleArchivedMisappliedPaymentDTRMappingError(any(), any());
    }
}
