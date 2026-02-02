package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.LogType;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.ReturnFileUploadResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.RefundFileUploadResource;

import java.util.List;

public interface CreditsIngestServices {
    RefundModel createRefundRequest(String transactionId, User createdBy, RefundModel refund);
    RefundModel updateRefundRequest(String transactionId, RefundModel refund);
    RefundModel submitRefundRequest(String transactionId, String refundRequestId, RefundSubmissionModel refund);
    AttachmentModel uploadAttachment(String refundRequestId, AttachmentUploadModel attachmentUpload);
    LogModel editAttachmentComment(String refundRequestId, String attachmentId, String comment);
    LogModel addRefundRequestLog(String refundRequestId, LogModel log);
    LogModel addRefundRequestLog(String refundRequestId, LogType type, String notes);
    boolean handleRefundException(String refundRequestId, boolean handled, boolean markAsUndeliverable, String notes);
    boolean handleRefundApproval(String refundRequestId, boolean approved, String notes);
    boolean handleRefundRevision(String refundRequestId, RefundModel refund);
    boolean deleteRefundRequest(String refundRequestId);
    boolean updateChargebackAllocations(String chargebackId, List<AllocationModel> allocations);
    boolean deleteInquiry(String chargebackId);
    boolean uploadChargebackFile(NewChargebackFileModel chargebackFile);
    CreditCardChargebackModel updateChargeback(CreditCardChargebackModel chargeback);
    boolean handleReturnException(String transactionId, User user, boolean markAsHandled, String notes);
    boolean uploadReturnFile(ReturnFileUploadResource returnFileUploadResource);
    RefundReversalModel submitRefundReversalRequest(RefundReversalModel reversal, String refundRequestId);
    ReturnFeeReversalModel submitReturnFeeReversalRequest(ReturnFeeReversalModel reversal, String returnId);
    RefundReversalModel approveRefundReversalRequest(RefundReversalModel reversal, String refundRequestId, String notes, boolean approved);
    MisappliedPaymentRequestModel submitNewMisappliedPaymentRequest(NewMisappliedPaymentRequestModel request);
    boolean handleMisappliedPaymentApproval(String requestId, boolean approved);
    boolean uploadRefundFile(NewRefundFileModel refundFile);
}