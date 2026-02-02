package com.charter.payment.archive.trans.query.api.controller;

import com.charter.payment.archive.persist.domain.ArchivedChargebackPaymentException;
import com.charter.payment.archive.persist.domain.ArchivedMisappliedPaymentException;
import com.charter.payment.archive.persist.domain.ArchivedRefundPaymentException;
import com.charter.payment.archive.persist.domain.ArchivedReturnPaymentException;
import com.charter.payment.archive.trans.query.ArchivedTransactionQueryOps;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.*;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Before;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ArchivedPaymentExceptionsControllerTests {

    @InjectMocks
    ArchivedPaymentExceptionsController controller;

    @Mock
    ArchivedTransactionQueryOps queryOps;

    @Mock
    ArchivedPaymentExceptionsMapper mapper;

    @Before
    public void setUp(){

    }

    @Test
    public void testFetchArchivedChargebackTransactions() throws IOException {

        ArchivedChargebackPaymentException archivedChargeback = new ArchivedChargebackPaymentException();
        archivedChargeback.setTransactionId("O442443");
        archivedChargeback.setLastFour("4444");
        archivedChargeback.setFirstSix("555555");
        archivedChargeback.setAccountNumber("1300173345");
        archivedChargeback.setCpsTransactionId("C37184");

        List<ArchivedChargebackPaymentException> archivedChargebacksList = new ArrayList<>();
        archivedChargebacksList.add(archivedChargeback);

        List<ChargebackRecordResource> chargebackRecordResourcesList = new ArrayList<>();
        ChargebackRecordResource chargebackRecordResource = new ChargebackRecordResource();
        chargebackRecordResource.setChargebackId("C37184");

        chargebackRecordResourcesList.add(chargebackRecordResource);

        when(queryOps.fetchArchivedChargebacks(any(String.class))).thenReturn(archivedChargebacksList);
        when(mapper.mapArchivedChargebackPaymentExceptionListToChargebackRecordResourceList(any())).thenReturn(chargebackRecordResourcesList);
        List<ChargebackRecordResource> chargebackRecordResources = controller.fetchArchivedChargebackTransactions("O442443");
        assertThat(String.valueOf(!chargebackRecordResources.isEmpty()), true);
    }

    @Test
    public void testFetchArchivedRefundTransactions() throws IOException {

        ArchivedRefundPaymentException archivedRefund = new ArchivedRefundPaymentException();
        archivedRefund.setTransactionId("O406917");
        archivedRefund.setLastFour("1347");
        archivedRefund.setSpcDivisionId("1300144412MSP.001");
        archivedRefund.setAccountId(Long.valueOf("635756119"));
        archivedRefund.setSpmId(29103620);

        List<ArchivedRefundPaymentException> archivedRefunds = new ArrayList<>();
        archivedRefunds.add(archivedRefund);

        List<RefundRequestResource> refundRequestResourcesList = new ArrayList<>();
        RefundRequestResource refundRequestResource = new RefundRequestResource();
        refundRequestResource.setRefundRequestId("O406917");

        refundRequestResourcesList.add(refundRequestResource);

        when(queryOps.fetchArchivedRefunds(any(String.class))).thenReturn(archivedRefunds);
        when(mapper.mapArchivedRefundPaymentExceptionListToRefundRequestResourceList(any())).thenReturn(refundRequestResourcesList);

        List<RefundRequestResource> refundRequestResources = controller.fetchArchivedRefundTransactions("O406917");
        assertThat(String.valueOf(!refundRequestResources.isEmpty()), true);
    }

    @Test
    public void testFetchArchivedReturnedTransactions() throws IOException {

        ArchivedReturnPaymentException archivedReturn = new ArchivedReturnPaymentException();
        archivedReturn.setTransactionId("O447229");
        archivedReturn.setLastFour("2343");
        archivedReturn.setAccountNumber("8347100019730855");

        ReturnRecordResource returnRecordResource = new ReturnRecordResource();
        returnRecordResource.setReturnId("37374");

        when(queryOps.fetchArchivedReturn(any(String.class))).thenReturn(archivedReturn);
        when(mapper.mapArchivedReturnPaymentExceptionToReturnRecordResource(any())).thenReturn(returnRecordResource);

        ReturnRecordResource retrunResourceResult = controller.fetchArchivedReturnTransactions("O447229");
        assertThat(String.valueOf(retrunResourceResult.getReturnId().equalsIgnoreCase(archivedReturn.getTransactionId())), true);
    }

    @Test
    public void testFetchArchivedMisappliedPayments() throws IOException {

        ArchivedMisappliedPaymentException archivedMisappliedPayment = new ArchivedMisappliedPaymentException();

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

        when(queryOps.fetchArchivedMisappliedPaymentExceptions(any(String.class))).thenReturn(Arrays.asList(archivedMisappliedPayment));
        when(mapper.mapArchivedMisappliedPaymentExceptionsToMisappliedPaymentRequestResources(any())).thenReturn(Arrays.asList(misappliedPaymentresource));

        List<MisappliedPaymentRequestResource> resultList = controller.fetchMisappliedPaymentTransactions("O440859");
        assertThat(String.valueOf(!resultList.isEmpty()),true);
    }
}