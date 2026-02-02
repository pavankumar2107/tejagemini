package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery;

import com.charter.payment.archive.persist.resource.MisappliedPaymentTasksResource;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ApprovalStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ExceptionStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.TaskStatus;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;

import java.util.List;

public interface ArchivedTransactionQueryServices {
    APIResponseContainerModel<List<ArchivedTransactionModel>> retrieveTransactions(TransactionSearchParamsModel searchParams, int page, int pageSize);
    ArchivedTransactionModel retrieveTransactionView(String transactionId ,DivisionUtility.DivisionQueryDetails divQueryDetails, Boolean invertStatus, String status);
    List<ArchivedTransactionsListViewModel> retrieveTransactionsView(TransactionSearchParamsModel searchParams);

    List<CreditCardChargebackModel> retrieveChargebacks(String transactionId);

    ElectronicFundsTransferReturnModel retrieveReturn(String transactionId);

    List<RefundModel> retrieveRefunds(String transactionId);

    List<MisappliedPaymentRequestModel> retrieveMisappliedPayments(String transactionId);

    APIResponseContainerModel<List<ArchivedTransactionModel>> retrieveRelatedPayments(String spmId, String cardToken, String accountNumber, String routingNumber, boolean isFailedPending);
    APIResponseContainerModel<List<ArchivedTransactionsListViewModel>> retrieveRelatedPaymentsView(String cardToken, String accountNumber, String routingNumber, boolean isFailedPending);
    List<MisappliedPaymentTasksResource> getMisappliedPaymentMyTasks(TaskStatus status);
    List<MisappliedPaymentTasksResource> getMisappliedPaymentPendingApprovals(ApprovalStatus status);

    List<RefundTasksResource> getRefundsMyTasks(TaskStatus status);
    List<RefundTasksResource> getRefundsPendingApprovals(ApprovalStatus status, DivisionUtility.DivisionQueryDetails divisionQueryDetails);
    List<RefundTasksResource> getRefundsExceptions(ExceptionStatus status, DivisionUtility.DivisionQueryDetails divisionQueryDetails);
}
