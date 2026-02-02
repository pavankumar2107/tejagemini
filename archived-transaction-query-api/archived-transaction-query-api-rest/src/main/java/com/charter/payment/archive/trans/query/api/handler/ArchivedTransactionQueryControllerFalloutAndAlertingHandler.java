package com.charter.payment.archive.trans.query.api.handler;

import com.charter.alerting.client.Alerting;
import com.charter.fallout.client.Fallout;
import com.charter.payment.api.common.controller.RestControllerFalloutAndAlertingHandler;
import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.*;
import com.charter.payment.archive.trans.query.api.controller.ArchivedTransactionQueryController;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionResource;
import com.charter.payment.common.exception.SystemException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ArchivedTransactionQueryControllerFalloutAndAlertingHandler extends RestControllerFalloutAndAlertingHandler {

    @Autowired
    public ArchivedTransactionQueryControllerFalloutAndAlertingHandler(Alerting alerting, Fallout fallout) {
        super(alerting, fallout, ArchivedTransactionQueryController.class, "/archived-transaction-query/v1");
    }

    public ArchivedTransactionQueryControllerFalloutAndAlertingHandler(Alerting alerting, Fallout fallout, Class componentClass, String baseEndpoint) {
        super(alerting, fallout, componentClass, baseEndpoint);
    }

    public SystemException handleArchivedFDPOPTTransactionsDTRMappingError(List<ArchivedFDPOTPTransaction> txns, Exception e){
        return handleDomainToResourceMappingError("transactions","ATQSRPTC.003", txns, e);
    }

    public SystemException handleArchivedRecurringTransactionsDTRMappingError(List<ArchivedRecurringTransaction> txns, Exception e){
        return handleDomainToResourceMappingError("transactions","ATQSRPTC.004", txns, e);
    }

    public SystemException handleArchivedPaymentTransactionsDTRMappingError(List<ArchivedFDPOTPRecurringTransaction> txns, Exception e){
        return handleDomainToResourceMappingError("transactions","ATQSRPTC.004", txns, e);
    }

    public SystemException handleArchivedChargebackPaymentExceptionsDTRMappingError(List<ArchivedChargebackPaymentException> txns, Exception e){
        return handleDomainToResourceMappingError("/chargebacks/{transId}","ATQFCTC.002", txns, e);
    }

    public SystemException handleArchivedChargebacksDTRMappingError(List<ArchivedChargeback> txns, Exception e){
        return handleDomainToResourceMappingError("/chargebacks/{transId}","ATQFCTC.002", txns, e);
    }

    public SystemException handleArchivedRefundPaymentExceptionsDTRMappingError(List<ArchivedRefundPaymentException> txns, Exception e){
        return handleDomainToResourceMappingError("/refunds/{transId}","ATQFRFTC.002", txns, e);
    }

    public SystemException handleArchivedReturnedPaymentExceptionDTRMappingError(ArchivedReturnPaymentException txn, Exception e){
        return handleDomainToResourceMappingError("/returns/{transId}","ATQFRTC.002", txn, e);
    }

    public SystemException handleArchivedMisappliedPaymentExceptionDTRMappingError(List<ArchivedMisappliedPaymentException> txns, Exception e){
        return handleDomainToResourceMappingError("/misapplied-payments/{transId}","ATQFMPTC.002", txns, e);
    }

    public SystemException handleArchivedMisappliedPaymentDTRMappingError(List<ArchivedMisappliedPayment> txns, Exception e){
        return handleDomainToResourceMappingError("/misapplied-payments/{transId}","ATQFMPTC.002", txns, e);
    }

    public SystemException handleFetchArchivedMisappliedPaymentTaskError(List<ArchivedMisappliedTask> txns, Exception e){
        return handleDomainToResourceMappingError("/misapplied-payments/my-tasks","ATQFMPTC.003", txns, e);
    }

    public SystemException handleArchivedRefundPaymentExceptionsViewDTRMappingError(List<ArchivedRefundTransaction> txns, Exception e){
        return handleDomainToResourceMappingError("/refunds/{transId}","ATQFRFTV.001", txns, e);
    }

    public SystemException handleArchivedReturnPaymentExceptionsViewDTRMappingError(List<ArchivedReturnedTransaction> txns, Exception e){
        return handleDomainToResourceMappingError("/refunds/{transId}","ATQFRETV.001", txns, e);
    }

    public SystemException handleFetchArchivedRefundMyTasksError(List<ArchivedRefundTask> txns, Exception e){
        return handleDomainToResourceMappingError("/refunds/my-tasks","ATQFRMTC.003", txns, e);
    }

    public SystemException handleFetchArchivedRefundPendingApprovalsError(List<ArchivedRefundTask> txns, Exception e){
        return handleDomainToResourceMappingError("/refunds/pending-approvals","ATQFRPA.003", txns, e);
    }

    public SystemException handleFetchArchivedRefundExceptionsError(List<ArchivedRefundTask> txns, Exception e){
        return handleDomainToResourceMappingError("/refunds/exceptions","ATQFRE.003", txns, e);
    }

    public SystemException handleArchivedPaymentViewDTRMappingError(List<PaymentTransactionResource> txns, Exception e){
        return handleDomainToResourceMappingError("/{transactionId}","ATVQFRETV.001", txns, e);
    }

    public SystemException handleArchivedPaymentListViewDTRMappingError(List<ArchivedTransaction> txns, Exception e){
        return handleDomainToResourceMappingError("transactionsViews","ATLVFRETV.001", txns, e);
    }
}
