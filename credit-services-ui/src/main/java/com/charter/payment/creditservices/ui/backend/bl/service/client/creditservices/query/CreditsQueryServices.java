package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ApprovalStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ExceptionStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.TaskStatus;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;

import java.util.List;
import java.util.Map;

/**
 * CreditsQueryServices
 */
public interface CreditsQueryServices {
    // get attachments
    List<AttachmentModel> getAttachments(String refundRequestId);
    List<AttachmentModel> getAttachmentsByAssociatedEntityId(String associatedEntityId);

    // get just one attachment
    AttachmentDataModel getAttachment(String refundRequestId, String attachmentId);

    // get refund logs
    List<LogModel> getLogs(String refundRequestId);

    // get my tasks
    APIResponseContainerModel<List<RefundModel>> getRefundsAssociatedWithCurrentUser(TaskStatus status, Integer page, Integer pageSize);

    // get refunds with status
    APIResponseContainerModel<List<RefundModel>> getRefundsWithExceptions(ExceptionStatus status, Integer page, Integer pageSize, DivisionUtility.DivisionQueryDetails divisionQueryDetails);
    APIResponseContainerModel<List<RefundModel>> getRefundsWithPendingApprovals(ApprovalStatus status, Integer page, Integer pageSize, DivisionUtility.DivisionQueryDetails divisionQueryDetails);

    Map<String, Map<String, RefundModel>> getRefundsByOriginalDepositTransactionId(List<String> originalDepositIds);
    List<RefundModel> getRefundsByOriginalDepositTransactionId(String originalDepositId);
    
    UnprocessedRecordsFileModel getUnprocessedRefundFile(String refundFileId);

    // get chargeback
    CreditCardChargebackModel getChargeback(String chargebackId);
    APIResponseContainerModel<List<CreditCardChargebackModel>> retrieveChargebacks(ChargebackSearchParamsModel searchParams, Integer page, Integer pageSize);
    List<UploadParseError> getChargebackParseErrors(String chargebackFileId);
    UnprocessedRecordsFileModel getUnprocessedChargebackRecordsFile(String chargebackFileId);
    List<CreditCardChargebackModel> getChargebacksByChargebackFileId(String chargebackFileId);

    APIResponseContainerModel<List<CreditCardChargebackFileUploadRecordModel>> getChargebackUploadHistory(Integer page, Integer pageSize);

    // get returns
    APIResponseContainerModel<List<ElectronicFundsTransferReturnModel>> retrieveReturns(ReturnSearchParamsModel searchParams);
    APIResponseContainerModel<List<ElectronicFundsTransferReturnModel>> getReturnsWithExceptions(SearchReturnExceptionModel searchParam, Integer page, Integer pageSize);
    APIResponseContainerModel<List<ReturnFileUploadRecordModel>> getReturnUploadHistory();
    UnprocessedRecordsFileModel getUnprocessedReturnRecordsFile(String returnFileId);
    List<UploadParseError> getReturnParseErrors(String returnFileId);
    int getReturnFeeAmount(String stateCOde);

    long getUnallocatedChargebacksCount(DivisionUtility.DivisionQueryDetails divisionQueryDetails);

    // get payment exceptions
    List<PaymentExceptionModel> getPaymentExceptionsByChargebackFileId(String chargebackFileId);
    List<PaymentExceptionModel> getPaymentExceptionsByOriginalDepositTransactionIds(List<String> originalDepositIds);

    // misapplied payments
    APIResponseContainerModel<List<MisappliedPaymentRequestModel>> getMisappliedPaymentsAssociatedWithCurrentUser(TaskStatus status, Integer page, Integer pageSize);
    APIResponseContainerModel<List<MisappliedPaymentRequestModel>> getMisappliedPaymentsWithPendingApprovals(ApprovalStatus status, Integer page, Integer pageSize, List<String> divisions, boolean invert);

    // get single refund
    RefundModel getRefund(String refundRequestId);

    APIResponseContainerModel<List<RefundFileUploadRecordModel>> getRefundUploadHistory(Integer page, Integer pageSize);
    List<UploadParseError> getRefundParseErrors(String refundFileId);
}
