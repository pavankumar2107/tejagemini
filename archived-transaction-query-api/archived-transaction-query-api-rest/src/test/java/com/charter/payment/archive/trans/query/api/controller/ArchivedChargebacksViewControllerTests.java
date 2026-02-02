package com.charter.payment.archive.trans.query.api.controller;

import com.charter.payment.archive.persist.domain.views.ArchivedChargeback;
import com.charter.payment.archive.trans.query.ArchivedTransactionViewQueryOps;
import com.charter.payment.archive.trans.query.api.handler.ArchivedTransactionQueryControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.ChargebackRecordResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper.ArchivedPaymentExceptionsViewMapper;
import com.charter.payment.common.exception.SystemException;
import org.junit.Before;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ArchivedChargebacksViewControllerTests {
    @InjectMocks
    ArchivedChargebacksViewController controller;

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
    public void testFetchArchivedChargebacks() throws IOException {

        ArchivedChargeback archivedChargeback = new ArchivedChargeback();
        archivedChargeback.setTransactionId("O442443");
        archivedChargeback.setLastFour("4444");
        archivedChargeback.setFirstSix("555555");
        archivedChargeback.setAccountNumber("1300173345");
        archivedChargeback.setCpsTransactionId("C37184");

        List<ArchivedChargeback> archivedChargebacksList = new ArrayList<>();
        archivedChargebacksList.add(archivedChargeback);

        List<ChargebackRecordResource> chargebackRecordResourcesList = new ArrayList<>();
        ChargebackRecordResource chargebackRecordResource = new ChargebackRecordResource();
        chargebackRecordResource.setChargebackId("C37184");

        chargebackRecordResourcesList.add(chargebackRecordResource);

        when(queryOps.fetchArchivedChargebacks(any(String.class))).thenReturn(archivedChargebacksList);
        when(mapper.mapArchivedChargebackListToChargebackRecordResourceList(any())).thenReturn(chargebackRecordResourcesList);
        List<ChargebackRecordResource> chargebackRecordResources = controller.fetchArchivedChargebacks("O442443");
        assertThat(String.valueOf(!chargebackRecordResources.isEmpty()), true);
    }

    @Test
    public void testFetchArchivedChargebacks_transIdNotFound() throws IOException {

        List<ArchivedChargeback> archivedChargebacksList = new ArrayList<>();

        List<ChargebackRecordResource> chargebackRecordResourcesList = new ArrayList<>();

        when(queryOps.fetchArchivedChargebacks(any(String.class))).thenReturn(archivedChargebacksList);
        when(mapper.mapArchivedChargebackListToChargebackRecordResourceList(any())).thenReturn(chargebackRecordResourcesList);
        List<ChargebackRecordResource> chargebackRecordResources = controller.fetchArchivedChargebacks("O442443");
        assertThat(String.valueOf(chargebackRecordResources.isEmpty()), true);
        assertThat(String.valueOf(chargebackRecordResourcesList.isEmpty()), true);
    }

    @Test
    public void testFetchArchivedChargebacks_mappingError() throws IOException {
        RuntimeException re = new RuntimeException("Error while mapping");
        SystemException se = new SystemException("System exception", "ErrorId", true);

        ArchivedChargeback archivedChargeback = new ArchivedChargeback();
        archivedChargeback.setTransactionId("O442443");
        archivedChargeback.setLastFour("4444");
        archivedChargeback.setFirstSix("555555");
        archivedChargeback.setAccountNumber("1300173345");
        archivedChargeback.setCpsTransactionId("C37184");

        List<ArchivedChargeback> archivedChargebacksList = new ArrayList<>();
        archivedChargebacksList.add(archivedChargeback);


        when(queryOps.fetchArchivedChargebacks(any(String.class))).thenReturn(archivedChargebacksList);
        when(mapper.mapArchivedChargebackListToChargebackRecordResourceList(any())).thenThrow(re);
        when(falloutAndAlertingHandler.handleArchivedChargebacksDTRMappingError(any(), any())).thenReturn(se);
        assertThrows(SystemException.class, () -> controller.fetchArchivedChargebacks("O4809"));


        verify(falloutAndAlertingHandler, times(1)).handleArchivedChargebacksDTRMappingError(any(), any());
    }
}
