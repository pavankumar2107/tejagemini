package com.charter.payment.creditservices.ui.backend.bl;

import com.charter.payment.archive.persist.resource.MisappliedPaymentTasksResource;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.ReturnFileUploadResource;

import java.util.List;
import java.util.Map;

public interface CreditServicesOps {
    // credit services query
    // refunds
    List<AttachmentModel> getAttachments(String refundRequestId);
    List<AttachmentModel> getAttachmentsByAssociatedEntityId(String associatedEntityId);
    AttachmentDataModel getAttachment(String refundRequestId, String attachmentId);
    List<LogModel> getLogs(String refundRequestId);
    APIResponseContainerModel<List<RefundTransactionModel>> getRefundsAssociatedWithCurrentUser(TaskStatus status, Integer page, Integer pageSize);
    APIResponseContainerModel<List<RefundTransactionModel>> getRefundsWithExceptions(ExceptionStatus status, Integer page, Integer pageSize);
    APIResponseContainerModel<List<RefundTransactionModel>> getRefundsWithPendingApprovals(ApprovalStatus status, Integer page, Integer pageSize);
    RefundModel getRefund(String refundRequestId);
    List<RefundModel> getArchivedRefunds(String transactionId);
    UnprocessedRecordsFileModel getUnprocessedRefundFile(String refundFileId);
    // chargebacks
    CreditCardChargebackModel getChargeback(String chargebackId);
    List<ChargebackTransactionModel> retrieveChargebacks(ChargebackSearchParamsModel searchParams);
    APIResponseContainerModel<SearchReturnModel<ChargebackTransactionModel>> retrieveChargebacks(ChargebackSearchParamsModel searchParams, Integer page, Integer pageSize);
    List<UploadParseError> getChargebackParseErrors(String chargebackFileId);
    UnprocessedRecordsFileModel getUnprocessedChargebackRecordsFile(String chargebackFileId);
    APIResponseContainerModel<List<CreditCardChargebackFileUploadRecordModel>> getChargebackUploadHistory(Integer page, Integer pageSize);
    long getUnallocatedChargebacksCount(DivisionUtility.DivisionQueryDetails divisionQueryDetails);
    List<CreditCardChargebackModel> getChargebacksByChargebackFileId(String chargebackFileId);
    List<PaymentExceptionModel> getPaymentExceptionsByChargebackFileId(String chargebackFileId);
    List<PaymentExceptionTransactionModel> getPaymentExceptionTransactionsByChargebackFileId(String chargebackFileId);
    List<CreditCardChargebackModel> getArchivedChargebacks(String transactionId);

    // returns
    APIResponseContainerModel<SearchReturnModel<TransactionModel>> retrieveReturns(ReturnSearchParamsModel searchParams);
    APIResponseContainerModel<List<TransactionModel>> getReturnsWithExceptions(SearchReturnExceptionModel searchParam, Integer page, Integer pageSize);
    List<TransactionModel> getReturnsWithExceptions(SearchReturnExceptionModel searchParam);
    APIResponseContainerModel<List<ReturnFileUploadRecordModel>> getReturnUploadHistory();
    UnprocessedRecordsFileModel getUnprocessedReturnRecordsFile(String returnFileId);
    ReturnFeeReversalModel submitReturnFeeReversalRequest(ReturnFeeReversalModel reversal, String returnId);
    ElectronicFundsTransferReturnModel getArchivedReturn(String transactionId);
    List<UploadParseError> getReturnParseErrors(String returnFileId);

    int getReturnFeeAmount(String transactionId);

    // credit services ingest

    // refunds
    RefundModel createRefundRequest(String transactionId, User createdBy, RefundModel refund);
    RefundModel updateRefundRequest(String transactionId, RefundModel refund);
    RefundModel submitRefundRequest(String transactionId, String refundRequestId, RefundSubmissionModel refund);
    List<UploadParseError> getRefundParseErrors(String refundFileId);
    AttachmentModel uploadAttachment(String refundRequestId, AttachmentUploadModel attachmentUpload);
    LogModel editAttachmentComment(String refundRequestId, String attachmentId, String comment);
    LogModel addRefundRequestLog(String refundRequestId, LogModel log);
    LogModel addRefundRequestLog(String refundRequestId, LogType type, String notes);
    boolean handleRefundException(String refundRequestId, boolean handled, boolean markAsUndeliverable, String notes);
    boolean handleRefundApproval(String refundRequestId, boolean approved, String notes);
    boolean handleRefundRevision(String refundRequestId, RefundModel refund);
    boolean deleteRefundRequest(String refundRequestId);
    RefundReversalModel submitRefundReversalRequest(RefundReversalModel reversal, String refundRequestId);
    RefundReversalModel approveRefundReversalRequest(RefundReversalModel reversal, String refundRequestId, String notes, boolean approved);
    boolean uploadRefundFile(NewRefundFileModel refundFile);
    APIResponseContainerModel<List<RefundFileUploadRecordModel>> getRefundUploadHistory(Integer page, Integer pageSize);
    List<RefundTasksResource> getArchivedRefundMyTasks(TaskStatus status);
    List<RefundTasksResource> getArchivedRefundPendingApprovals(ApprovalStatus status);
    List<RefundTasksResource> getArchivedRefundExceptions(ExceptionStatus status);

    // chargebacks
    boolean uploadChargebackFile(NewChargebackFileModel chargebackFile);
    boolean updateChargebackAllocations(String chargebackId, List<AllocationModel> allocations);
    boolean respondedToInquiry(String chargebackId);
    CreditCardChargebackModel updateChargeback(CreditCardChargebackModel chargeback);
    // returns
    boolean handleReturnException(String transactionId, User user, boolean markAsHandled, String notes);
    boolean uploadReturnFile(ReturnFileUploadResource returnFileUploadResource);

    // transaction query
    APIResponseContainerModel<SearchReturnModel<TransactionModel>> retrieveTransactions(TransactionSearchParamsModel searchParams);

    APIResponseContainerModel<SearchReturnModel<ArchivedTransactionModel>> retrieveArchivedTransactions(TransactionSearchParamsModel searchParams, Integer page, Integer pageSize);

    TransactionModel retrieveTransaction(String transactionId);
    TransactionModel retrieveTransactionByAuthId(String authId);

    List<TransactionModel> retrieveTransactions(List<String> depositIds);
    List<TransactionModel> retrieveTransactionsOnly(List<String> depositIds);

    // TODO: remove this? or keep it as a utility function in case it is needed later?
    Map<String, Map<String, RefundModel>> retrieveTransactionsRefunds(List<String> depositIds);

    // restrictions query
    APIResponseContainerModel<SearchReturnModel<RestrictionModel>> retrieveRestrictions(RestrictionSearchParamsModel searchParams);
    RestrictionModel createRestriction(RestrictionRequestModel restrictionRequest);
    RestrictionModel updateRestriction(String restrictionId, RestrictionRequestModel restrictionRequest);

    // payment-methods-api query
    boolean checkAccountExists(CustomerIdentityModel customerIdentity);
    List<AccountModel> retrieveAccountInformation(CustomerIdentityModel customerIdentity);

    // misapplied payments
    MisappliedPaymentRequestModel submitNewMisappliedPaymentRequest(NewMisappliedPaymentRequestModel request);
    APIResponseContainerModel<List<TransactionModel>> retrieveRelatedPayments(String spsTransId);
    APIResponseContainerModel<List<ArchivedTransactionsListViewModel>> retrieveRelatedPaymentsView(String transactionId, boolean isFailedPending,DivisionUtility.DivisionQueryDetails divisionQueryDetails);

    APIResponseContainerModel<List<ArchivedTransactionModel>> retrieveRelatedArchivedPayments(String spsTransId, boolean isFailedPending);
    APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> getMisappliedPaymentsAssociatedWithCurrentUser(TaskStatus status, Integer page, Integer pageSize);
    APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> getMisappliedPaymentsWithPendingApprovals(ApprovalStatus status, Integer page, Integer pageSize, List<String> divisions, boolean invert);
    List<MisappliedPaymentRequestModel> getArchivedMisappliedPayments (String transactionId);
    boolean handleMisappliedPaymentApproval(String requestId, boolean approved);
    List<MisappliedPaymentTasksResource> getArchivedMisappliedMyTasks(TaskStatus status);
    List<MisappliedPaymentTasksResource> getArchivedMisappliedPendingApprovals(ApprovalStatus status);

    // payment-methods-blacklist-api query
    APIResponseStatusModel uploadBlacklistBulkFile(String filename, String file);
    APIResponseContainerModel<List<BlacklistFileModel>> getBlacklistFileUploadHistory(Integer pageSize, Integer page);

    List<UploadParseError> getBlacklistParseErrors(String blacklistFileId);
    
    // divisions
    List<String> getRestrictedDivisionIds();
    List<String> getActiveDivisionIds();
    SearchReturnModel<ArchivedTransactionsListViewModel> retrieveArchivedTransactionsView(TransactionSearchParamsModel searchParams);

    ArchivedTransactionModel retrieveArchivedTransactionView(String transactionId ,DivisionUtility.DivisionQueryDetails divQueryDetails, Boolean invertStatus, String status);

}
