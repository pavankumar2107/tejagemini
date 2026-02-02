package com.charter.payment.creditservices.ui.backend.bl;

import com.charter.payment.archive.persist.resource.MisappliedPaymentTasksResource;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.api.model.mapper.CreditServicesUIBackendAPIMapper;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.ArchivedTransactionQueryServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.CreditsIngestServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.config.CreditsConfigServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.ReturnFileUploadResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.CreditsQueryServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.PaymentHelperServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.RestrictionsServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.OrganizationDivisions;
import com.charter.payment.creditservices.ui.backend.bl.service.client.spm.StoredPaymentMethodServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.TransactionQueryServices;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.PaymentTransactionStatusResource;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;

import com.charter.payment.paymentmethods.blacklist.client.BlacklistedPaymentMethodServices;
import com.charter.payment.paymentmethods.blacklist.client.resource.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@Validated
@Component
public class CreditServicesOpsImpl implements CreditServicesOps {
    private final Integer multiEndpointRequestChunkSize;

    private final CreditsConfigServices creditsConfigServices;
    private final CreditsQueryServices creditsQueryServices;
    private final CreditsIngestServices creditsIngestServices;
    private final TransactionQueryServices transactionQueryServices;
    private final ArchivedTransactionQueryServices archivedTransactionQueryServices;
    private final RestrictionsServices restrictionsServices;
    private final PaymentHelperServices paymentHelperServices;
    private final BlacklistedPaymentMethodServices blacklistServices;
    private final StoredPaymentMethodServices storedPaymentMethodServices;
    private final AuthenticationHandler authHandler;
    private final CreditServicesUIBackendAPIMapper mapper;
    private final Integer maxPageSize;
    private final Integer defaultPageSize;
    private final ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServices;
    private final DivisionUtility divisionUtility;
    private final OrganizationDivisions organizationDivisions;

    public CreditServicesOpsImpl(
            CreditsConfigServices creditsConfigServices,
            CreditsQueryServices creditsQueryServices,
            CreditsIngestServices creditsIngestServices,
            TransactionQueryServices transactionQueryServices,
            ArchivedTransactionQueryServices archivedTransactionQueryServices,
            RestrictionsServices restrictionsServices,
            PaymentHelperServices paymentHelperServices,
            BlacklistedPaymentMethodServices blacklistServices,
            StoredPaymentMethodServices storedPaymentMethodServices,
            CreditServicesUIBackendProperties properties,
            AuthenticationHandler authHandler,
            CreditServicesUIBackendAPIMapper mapper,
            ServiceConfigPropertyHelperServicesImpl serviceConfigPropertyHelperServices,
            DivisionUtility divisionUtility, OrganizationDivisions organizationDivisions) {
        this.creditsIngestServices = creditsIngestServices;
        this.creditsQueryServices = creditsQueryServices;
        this.creditsConfigServices = creditsConfigServices;
        this.transactionQueryServices = transactionQueryServices;
        this.archivedTransactionQueryServices = archivedTransactionQueryServices;
        this.restrictionsServices = restrictionsServices;
        this.paymentHelperServices = paymentHelperServices;
        this.blacklistServices = blacklistServices;
        this.storedPaymentMethodServices = storedPaymentMethodServices;
        this.authHandler = authHandler;
        this.mapper = mapper;
        this.multiEndpointRequestChunkSize = properties.getMultiEndpointRequestChunkSize();
        this.maxPageSize = properties.getMaxPageSize();
        this.defaultPageSize = properties.getPagination().getDefaultPageSize();
        this.serviceConfigPropertyHelperServices = serviceConfigPropertyHelperServices;
        this.divisionUtility = divisionUtility;
        this.organizationDivisions = organizationDivisions;
    }

    @Override
    public List<AttachmentModel> getAttachments(String refundRequestId) {
        try {
            return this.creditsQueryServices.getAttachments(refundRequestId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<AttachmentModel> getAttachmentsByAssociatedEntityId(String associatedEntityId) {
        try {
            return this.creditsQueryServices.getAttachmentsByAssociatedEntityId(associatedEntityId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public AttachmentDataModel getAttachment(String refundRequestId, String attachmentId) {
        try {
            return this.creditsQueryServices.getAttachment(refundRequestId, attachmentId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<LogModel> getLogs(String refundRequestId) {
        try {
            return this.creditsQueryServices.getLogs(refundRequestId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<List<RefundTransactionModel>> getRefundsAssociatedWithCurrentUser(TaskStatus status, Integer page, Integer pageSize) {
        try {
            APIResponseContainerModel<List<RefundTransactionModel>> refundTransactionsResponse = new APIResponseContainerModel<>();
            List<RefundTransactionModel> refundTransactions = new ArrayList<>();

            APIResponseContainerModel<List<RefundModel>> userRefunds = this.creditsQueryServices.getRefundsAssociatedWithCurrentUser(status, page, pageSize);

            Map<String,List<RefundModel>> userRefundsGroupedByOriginalTransactionId = userRefunds.getBody().stream().collect(Collectors.groupingBy(RefundModel::getOriginalTransId));

            List<String> originalTransactionIds = new ArrayList<>(userRefundsGroupedByOriginalTransactionId.keySet());

            //retrieve all original transactions using for the refunds made by user with transactionId
            List<TransactionModel> transactions = this.transactionQueryServices.retrieveTransactions(originalTransactionIds);

            //retrieve all refunds made on the transactionIds
            Map<String, Map<String, RefundModel>> refundsByOriginalDepositTransactionId = this.retrieveTransactionsRefunds(originalTransactionIds);

            for (TransactionModel transaction: transactions){
                transaction.setRefunds(refundsByOriginalDepositTransactionId.get(transaction.getPaymentTransaction().getCpsTransId()));

                List<RefundModel> userRefundsForOriginalTransaction = userRefundsGroupedByOriginalTransactionId.get(transaction.getPaymentTransaction().getCpsTransId());

                for(RefundModel userRefund :userRefundsForOriginalTransaction ) {
                    RefundTransactionModel refundTransaction = new RefundTransactionModel();
                    refundTransaction.setRefund(userRefund);
                    refundTransaction.setTransaction(transaction);
                    refundTransactions.add(refundTransaction);
                }
            }
            refundTransactionsResponse.setBody(refundTransactions);
            refundTransactionsResponse.setHasNextPage(userRefunds.isHasNextPage());
            refundTransactionsResponse.setHasPrevPage(userRefunds.isHasNextPage());
            refundTransactionsResponse.setMaxPage(userRefunds.getMaxPage());
            refundTransactionsResponse.setTotalResults(userRefunds.getTotalResults());
            refundTransactionsResponse.setPageSize(userRefunds.getPageSize());
            refundTransactionsResponse.setPage(userRefunds.getPage());

            return refundTransactionsResponse;
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<List<RefundTransactionModel>> getRefundsWithExceptions(ExceptionStatus status, Integer page, Integer pageSize) {
        try {
            APIResponseContainerModel<List<RefundTransactionModel>> refundTransactionsResponse = new APIResponseContainerModel<>();
            List<RefundTransactionModel> refundTransactions = new ArrayList<>();

            DivisionUtility.DivisionQueryDetails divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization());

            APIResponseContainerModel<List<RefundModel>> refunds = this.creditsQueryServices.getRefundsWithExceptions(status, page, pageSize, divisionQueryDetails);
            Map<String,List<RefundModel>> refundsGroupedByOriginalDepTransId = refunds.getBody().stream().collect(Collectors.groupingBy(RefundModel::getOriginalTransId));
            List<String> originalDepTransactionIds = new ArrayList<>(refundsGroupedByOriginalDepTransId.keySet());
            List<TransactionModel> transactions = transactionQueryServices.retrieveTransactions(originalDepTransactionIds);

            for (RefundModel refund : refunds.getBody()) {
                Optional<TransactionModel> optionalTransaction = transactions.stream().filter(t -> t.getPaymentTransaction().getCpsTransId().equalsIgnoreCase(refund.getTransactionId())).findFirst();

                RefundTransactionModel refundTransaction = new RefundTransactionModel();
                refundTransaction.setRefund(refund);
                refundTransaction.setTransaction(optionalTransaction.get());

                refundTransactions.add(refundTransaction);
            }

            refundTransactionsResponse.setBody(refundTransactions);
            refundTransactionsResponse.setHasNextPage(refunds.isHasNextPage());
            refundTransactionsResponse.setHasPrevPage(refunds.isHasNextPage());
            refundTransactionsResponse.setMaxPage(refunds.getMaxPage());
            refundTransactionsResponse.setTotalResults(refunds.getTotalResults());
            refundTransactionsResponse.setPageSize(refunds.getPageSize());
            refundTransactionsResponse.setPage(refunds.getPage());

            return refundTransactionsResponse;
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<List<RefundTransactionModel>> getRefundsWithPendingApprovals(ApprovalStatus status, Integer page, Integer pageSize) {
        try {
            APIResponseContainerModel<List<RefundTransactionModel>> refundTransactionsResponse = new APIResponseContainerModel<>();
            List<RefundTransactionModel> refundTransactions = new ArrayList<>();

            DivisionUtility.DivisionQueryDetails divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization());

            APIResponseContainerModel<List<RefundModel>> refunds = this.creditsQueryServices.getRefundsWithPendingApprovals(status, page, pageSize, divisionQueryDetails);
            Map<String,List<RefundModel>> refundsGroupedByOriginalDepTransId = refunds.getBody().stream().collect(Collectors.groupingBy(RefundModel::getOriginalTransId));
            List<String> originalDepTransactionIds = new ArrayList<>(refundsGroupedByOriginalDepTransId.keySet());
            List<TransactionModel> transactions = transactionQueryServices.retrieveTransactions(originalDepTransactionIds);

            for (RefundModel refund : refunds.getBody()) {
                Optional<TransactionModel> optionalTransaction = transactions.stream().filter(t -> t.getPaymentTransaction().getCpsTransId().equalsIgnoreCase(refund.getTransactionId())).findFirst();

                RefundTransactionModel refundTransaction = new RefundTransactionModel();
                refundTransaction.setRefund(refund);
                refundTransaction.setTransaction(optionalTransaction.get());

                refundTransactions.add(refundTransaction);
            }

            refundTransactionsResponse.setBody(refundTransactions);
            refundTransactionsResponse.setHasNextPage(refunds.isHasNextPage());
            refundTransactionsResponse.setHasPrevPage(refunds.isHasNextPage());
            refundTransactionsResponse.setMaxPage(refunds.getMaxPage());
            refundTransactionsResponse.setTotalResults(refunds.getTotalResults());
            refundTransactionsResponse.setPageSize(refunds.getPageSize());
            refundTransactionsResponse.setPage(refunds.getPage());

            return refundTransactionsResponse;
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public RefundModel createRefundRequest(String transactionId, User createdBy, RefundModel refund) {
        try {
            return this.creditsIngestServices.createRefundRequest(transactionId, createdBy, refund);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public RefundModel updateRefundRequest(String transactionId, RefundModel refund) {
        try {
            return this.creditsIngestServices.updateRefundRequest(transactionId, refund);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public RefundModel submitRefundRequest(String transactionId, String refundRequestId, RefundSubmissionModel refund) {
        try {
            return this.creditsIngestServices.submitRefundRequest(transactionId, refundRequestId, refund);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public RefundReversalModel submitRefundReversalRequest(RefundReversalModel reversal, String refundRequestId) {
        try {
            return this.creditsIngestServices.submitRefundReversalRequest(reversal, refundRequestId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public ReturnFeeReversalModel submitReturnFeeReversalRequest(ReturnFeeReversalModel reversal, String returnId) {
        try {
            return this.creditsIngestServices.submitReturnFeeReversalRequest(reversal, returnId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public RefundReversalModel approveRefundReversalRequest(RefundReversalModel reversal, String refundRequestId, String notes, boolean approved) {
        try {
            return this.creditsIngestServices.approveRefundReversalRequest(reversal, refundRequestId, notes, approved);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public AttachmentModel uploadAttachment(String refundRequestId, AttachmentUploadModel attachmentUpload) {
        try {
            return this.creditsIngestServices.uploadAttachment(refundRequestId, attachmentUpload);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public LogModel editAttachmentComment(String refundRequestId, String attachmentId, String comment) {
        try {
            return this.creditsIngestServices.editAttachmentComment(refundRequestId, attachmentId, comment);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public LogModel addRefundRequestLog(String refundRequestId, LogModel log) {
        try {
            return this.creditsIngestServices.addRefundRequestLog(refundRequestId, log);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public LogModel addRefundRequestLog(String refundRequestId, LogType type, String notes) {
        try {
            return this.creditsIngestServices.addRefundRequestLog(refundRequestId, type, notes);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean handleRefundException(String refundRequestId, boolean handled, boolean markAsUndeliverable, String notes) {
        try {
            return this.creditsIngestServices.handleRefundException(refundRequestId, handled, markAsUndeliverable, notes);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean handleRefundApproval(String refundRequestId, boolean approved, String notes) {
        boolean success;
        try {
            success = this.creditsIngestServices.handleRefundApproval(refundRequestId, approved, notes);
        } catch (Exception ex) {
            throw ex;
        }

        if (!success) {
            log.error("Could not handle refund approval: {}, {}, {}", refundRequestId, approved, notes);
            return false;
        }

        RefundSubmissionModel refundModelShell = new RefundSubmissionModel();
        refundModelShell.setRefundRequestId(refundRequestId);
        refundModelShell.setRefundMethod(RefundMethod.ORIGINAL); // TODO
        
        return true;
    }

    @Override
    public boolean handleRefundRevision(String refundRequestId, RefundModel refund) {
        try {
            return this.creditsIngestServices.handleRefundRevision(refundRequestId, refund);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean deleteRefundRequest(String refundRequestId) {
        try {
            return this.creditsIngestServices.deleteRefundRequest(refundRequestId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean updateChargebackAllocations(String chargebackId, List<AllocationModel> allocations) {
        try {
            return this.creditsIngestServices.updateChargebackAllocations(chargebackId, allocations);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean respondedToInquiry(String chargebackId) {
        try {
            return this.creditsIngestServices.deleteInquiry(chargebackId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public CreditCardChargebackModel updateChargeback(CreditCardChargebackModel chargeback) {
        try {
            return this.creditsIngestServices.updateChargeback(chargeback);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<List<CreditCardChargebackFileUploadRecordModel>> getChargebackUploadHistory(Integer page, Integer pageSize) {
        try {
            return this.creditsQueryServices.getChargebackUploadHistory(page, pageSize);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<List<RefundFileUploadRecordModel>> getRefundUploadHistory(Integer page, Integer pageSize) {
        try {
            return this.creditsQueryServices.getRefundUploadHistory(page, pageSize);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<RefundTasksResource> getArchivedRefundMyTasks(TaskStatus status) {
        return archivedTransactionQueryServices.getRefundsMyTasks(status);
    }

    @Override
    public List<RefundTasksResource> getArchivedRefundPendingApprovals(ApprovalStatus status) {
        DivisionUtility.DivisionQueryDetails divisionQueryDetails = divisionUtility
                .getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization());
        return archivedTransactionQueryServices.getRefundsPendingApprovals(status, divisionQueryDetails);
    }

    @Override
    public List<RefundTasksResource> getArchivedRefundExceptions(ExceptionStatus status) {
        DivisionUtility.DivisionQueryDetails divisionQueryDetails = divisionUtility
                .getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization());
        return archivedTransactionQueryServices.getRefundsExceptions(status, divisionQueryDetails);
    }

    @Override
    public long getUnallocatedChargebacksCount(DivisionUtility.DivisionQueryDetails divisionQueryDetails) {
        try {
            return this.creditsQueryServices.getUnallocatedChargebacksCount(divisionQueryDetails);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<PaymentExceptionTransactionModel> getPaymentExceptionTransactionsByChargebackFileId(String chargebackFileId) {
        try {
            List<PaymentExceptionModel> pes = this.creditsQueryServices.getPaymentExceptionsByChargebackFileId(chargebackFileId);
            List<String> depositIds = pes.stream()
                    .map(PaymentExceptionModel::getOriginalTransId)
                    .collect(Collectors.toList());

            List<TransactionModel> transactions = new ArrayList<>();

            for (int i = 0; i < depositIds.size(); i += this.multiEndpointRequestChunkSize) {
                List<String> sub = depositIds.subList(i, Math.min(depositIds.size(), i + this.multiEndpointRequestChunkSize));
                transactions.addAll(this.retrieveTransactionsOnly(sub));
            }

            List<PaymentExceptionTransactionModel> paymentExceptionTransactions = new ArrayList<>();
            for (PaymentExceptionModel pe : pes) {
                PaymentExceptionTransactionModel pet = new PaymentExceptionTransactionModel();
                pet.setPaymentException(pe);
                pet.setTransaction(transactions.stream().filter(
                        transaction -> transaction.getPaymentTransaction().getCpsTransId().equals(pe.getOriginalTransId())).findFirst().orElse(null)
                );

                paymentExceptionTransactions.add(pet);
            }

            return paymentExceptionTransactions;
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public RefundModel getRefund(String refundRequestId) {
        try {
            return this.creditsQueryServices.getRefund(refundRequestId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<PaymentExceptionModel> getPaymentExceptionsByChargebackFileId(String chargebackFileId) {
        try {
            return this.creditsQueryServices.getPaymentExceptionsByChargebackFileId(chargebackFileId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<CreditCardChargebackModel> getChargebacksByChargebackFileId(String chargebackFileId) {
        try {
            return this.creditsQueryServices.getChargebacksByChargebackFileId(chargebackFileId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public CreditCardChargebackModel getChargeback(String chargebackId) {
        try {
            return this.creditsQueryServices.getChargeback(chargebackId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<ChargebackTransactionModel> retrieveChargebacks(ChargebackSearchParamsModel searchParams) {
        try {
            APIResponseContainerModel<SearchReturnModel<ChargebackTransactionModel>> apiResponseContainerModel = this.retrieveChargebacks(searchParams, null, null);
            return apiResponseContainerModel.getBody().getRecords();
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public MisappliedPaymentRequestModel submitNewMisappliedPaymentRequest(NewMisappliedPaymentRequestModel request) {
        try {
            if(!validateMisappliedPaymentRequest(request)){
                throw new ValidationException("Misapplied payment creation failed as the request has an invalid division");
            }
            return this.creditsIngestServices.submitNewMisappliedPaymentRequest(request);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> getMisappliedPaymentsAssociatedWithCurrentUser(TaskStatus status, Integer page, Integer pageSize) {
        try {
            APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> mpsWithTransactionsResponse = new APIResponseContainerModel<>();
            List<MisappliedPaymentTransactionModel> mpsWithTransactions = new ArrayList<>();

            APIResponseContainerModel<List<MisappliedPaymentRequestModel>> mps = this.creditsQueryServices.getMisappliedPaymentsAssociatedWithCurrentUser(status, page, pageSize);
        
            for (MisappliedPaymentRequestModel mp : mps.getBody()) {
                TransactionModel transaction = this.retrieveTransaction(mp.getOriginalTransId());
                MisappliedPaymentTransactionModel mpWithTransaction = new MisappliedPaymentTransactionModel();
                
                mpWithTransaction.setMisappliedPayment(mp);
                mpWithTransaction.setTransaction(transaction);

                mpsWithTransactions.add(mpWithTransaction);
            }

            mpsWithTransactionsResponse.setBody(mpsWithTransactions);
            mpsWithTransactionsResponse.setHasNextPage(mps.isHasNextPage());
            mpsWithTransactionsResponse.setHasPrevPage(mps.isHasNextPage());
            mpsWithTransactionsResponse.setMaxPage(mps.getMaxPage());
            mpsWithTransactionsResponse.setTotalResults(mps.getTotalResults());
            mpsWithTransactionsResponse.setPageSize(mps.getPageSize());
            mpsWithTransactionsResponse.setPage(mps.getPage());

            return mpsWithTransactionsResponse;
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> getMisappliedPaymentsWithPendingApprovals(ApprovalStatus status, Integer page, Integer pageSize, List<String> divisions, boolean invert) {
        try {
            APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> mpsWithTransactionsResponse = new APIResponseContainerModel<>();
            List<MisappliedPaymentTransactionModel> mpsWithTransactions = new ArrayList<>();

            APIResponseContainerModel<List<MisappliedPaymentRequestModel>> mps = this.creditsQueryServices.getMisappliedPaymentsWithPendingApprovals(status, page, pageSize, divisions, invert);
            for (MisappliedPaymentRequestModel mp : mps.getBody()) {
                TransactionModel transaction = this.retrieveTransaction(mp.getOriginalTransId());
                MisappliedPaymentTransactionModel mpWithTransaction = new MisappliedPaymentTransactionModel();

                mpWithTransaction.setMisappliedPayment(mp);
                mpWithTransaction.setTransaction(transaction);

                mpsWithTransactions.add(mpWithTransaction);
            }

            mpsWithTransactionsResponse.setBody(mpsWithTransactions);
            mpsWithTransactionsResponse.setHasNextPage(mps.isHasNextPage());
            mpsWithTransactionsResponse.setHasPrevPage(mps.isHasNextPage());
            mpsWithTransactionsResponse.setMaxPage(mps.getMaxPage());
            mpsWithTransactionsResponse.setTotalResults(mps.getTotalResults());
            mpsWithTransactionsResponse.setPageSize(mps.getPageSize());
            mpsWithTransactionsResponse.setPage(mps.getPage());

            return mpsWithTransactionsResponse;
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean handleMisappliedPaymentApproval(String requestId, boolean approved) {
        try {
            return this.creditsIngestServices.handleMisappliedPaymentApproval(requestId, approved);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<MisappliedPaymentTasksResource> getArchivedMisappliedMyTasks(TaskStatus status) {
        return archivedTransactionQueryServices.getMisappliedPaymentMyTasks(status);
    }

    @Override
    public List<MisappliedPaymentTasksResource> getArchivedMisappliedPendingApprovals(ApprovalStatus status) {
        return archivedTransactionQueryServices.getMisappliedPaymentPendingApprovals(status);
    }

    @Override
    public APIResponseContainerModel<List<TransactionModel>> retrieveRelatedPayments(String spsTransId) {
        try {
            TransactionModel transaction = this.transactionQueryServices.retrieveTransaction(spsTransId);
            if (transaction == null) {
                throw new ValidationException("No transaction found for transId: " + spsTransId);
            }
            
            String spmId = transaction.getPaymentTransaction().getPayment().getSpmId();

            // get payment method information
            String cardToken = "";
            String accountNumber = "";
            String routingNumber = "";

            if (spmId != null) {
                try {
                    PaymentMethodInfoModel paymentMethod = this.storedPaymentMethodServices.getPaymentMethodById(spmId, transaction.getPaymentTransaction().getAllocations().get(0));
                    if (paymentMethod instanceof CreditCardModel) {
                        CreditCardModel cc = (CreditCardModel)paymentMethod;
                        cardToken = cc.getCardAuth().getAuthToken();
                    } else if (paymentMethod instanceof ElectronicFundsTransferModel) {
                        ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel)paymentMethod;
                        accountNumber = eft.getAccountNumber();
                        routingNumber = eft.getRoutingNumber();
                    }
                } catch (Exception ex) {
                    // suppress
                    log.error("Unable to retrieve SPM info from SPM service for SPM ID: {}", spmId, ex);
                }
            }

            if (isEmpty(cardToken) && isEmpty(accountNumber) && isEmpty(routingNumber)) {
                PaymentMethodIdentifier pmIdentifier = transaction.getPaymentTransaction().getPayment().getPaymentMethodIdentifier();

                if (pmIdentifier == PaymentMethodIdentifier.CC) {
                    CreditCardModel cc = (CreditCardModel) transaction.getPaymentTransaction().getPayment().getPaymentMethodInfo();

                    cardToken = cc.getCardAuth().getAuthToken();
                } else if (pmIdentifier == PaymentMethodIdentifier.EFT) {
                    ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel) transaction.getPaymentTransaction().getPayment().getPaymentMethodInfo();

                    accountNumber = eft.getAccountNumber();
                    routingNumber = eft.getRoutingNumber();
                } else {
                    throw new ValidationException("Unable to get related payments for payment method of " + pmIdentifier);
                }
            }
            APIResponseContainerModel<List<TransactionModel>> relatedTransactions;
            relatedTransactions = this.transactionQueryServices.retrieveRelatedPayments(cardToken, accountNumber, routingNumber);
            List<TransactionModel> unqualifiedTransactions = relatedTransactions.getBody();
            List<TransactionModel> qualifiedTransactions = fullyQualifyTransactions(unqualifiedTransactions);
            relatedTransactions.setBody(qualifiedTransactions);

            return relatedTransactions;

        } catch (Exception ex) {
            throw ex;
        }
    }
    @Override
    public APIResponseContainerModel<List<ArchivedTransactionsListViewModel>> retrieveRelatedPaymentsView(String transactionId , boolean isFailedPending, DivisionUtility.DivisionQueryDetails divisionQueryDetails) {
        ArchivedTransactionModel archivedTransaction = null;
        try {
            String status = PaymentTransactionStatusResource.COMPLETE.name();
            Boolean invertStatus = false;

            if(isFailedPending){
                invertStatus =  true;
            }

            archivedTransaction = archivedTransactionQueryServices.retrieveTransactionView(transactionId, divisionQueryDetails ,invertStatus, status );
        } catch (Exception ex) {
            throw ex;
        }
        if (archivedTransaction == null) {
            throw new ValidationException("No transaction found for transId: " + transactionId);
        }

        PaymentMethodInfoModel paymentMethod = archivedTransaction.getPaymentTransaction().getPayment().getPaymentMethodInfo();
        String cardToken = "";
        String accountNumber = "";
        String routingNumber = "";
        if (paymentMethod instanceof CreditCardModel) {
            CreditCardModel cc = (CreditCardModel)paymentMethod;
            cardToken = cc.getCardAuth().getAuthToken();
        } else if (paymentMethod instanceof ElectronicFundsTransferModel) {
            ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel)paymentMethod;
            accountNumber = eft.getAccountNumber();
            routingNumber = eft.getRoutingNumber();
        }

        List<ArchivedTransactionsListViewModel> archivedTransactionsView = null;
        return archivedTransactionQueryServices.retrieveRelatedPaymentsView(cardToken, accountNumber, routingNumber, isFailedPending);
    }

    @Override
    public APIResponseContainerModel<List<ArchivedTransactionModel>> retrieveRelatedArchivedPayments(String spsTransId, boolean isFailedPending) {
        try {
            List<PaymentMethodType> pmType = new ArrayList<>();
            pmType.add(PaymentMethodType.ALL);
            List<PaymentTransactionStatusResource> statusList = new ArrayList<>();
            statusList.add(PaymentTransactionStatusResource.COMPLETE);
            List<String> sortBy = new ArrayList<>();
            sortBy.add("receiptTimestamp");
            List<String> sortDir = new ArrayList<>();
            sortDir.add("DESC");
            TransactionSearchParamsModel searchParams = new TransactionSearchParamsModel(
                    null,
                    null,
                    null,
                    spsTransId,
                    null,
                    null,
                    null,
                    null,
                    null,
                    AmountComparator.EQUALS,
                    null,
                    null,
                    pmType,
                    TransactionType.ALL,
                    statusList,
                    isFailedPending,
                    sortBy,
                    sortDir,
                    divisionUtility.getDivisionQueryDetailsForOrganization
                            (authHandler.getCurrentUser().getSelectedOrganization()));

            ArchivedTransactionModel transaction = this.archivedTransactionQueryServices.retrieveTransactions(searchParams, 1, 10).getBody().size() > 0
                                                                ? this.archivedTransactionQueryServices.retrieveTransactions(searchParams, 1, 10).getBody().get(0) : null;
            if (transaction == null) {
                throw new ValidationException("No transaction found for transId: " + spsTransId);
            }

            String spmId = transaction.getPaymentTransaction().getPayment().getSpmId();

            // get payment method information
            String cardToken = "";
            String accountNumber = "";
            String routingNumber = "";

            if (!Objects.equals(spmId, "null")) {
                try {
                    PaymentMethodInfoModel paymentMethod = this.storedPaymentMethodServices.getPaymentMethodById(spmId, transaction.getPaymentTransaction().getAllocations().get(0));
                    if (paymentMethod instanceof CreditCardModel) {
                        CreditCardModel cc = (CreditCardModel)paymentMethod;
                        cardToken = cc.getCardAuth().getAuthToken();
                    } else if (paymentMethod instanceof ElectronicFundsTransferModel) {
                        ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel)paymentMethod;
                        accountNumber = eft.getAccountNumber();
                        routingNumber = eft.getRoutingNumber();
                    }
                } catch (Exception ex) {
                    // suppress
                    log.error("Unable to retrieve SPM info from SPM service for SPM ID: {}", spmId, ex);
                }
            }

            if (isEmpty(cardToken) && isEmpty(accountNumber) && isEmpty(routingNumber)) {
                PaymentMethodIdentifier pmIdentifier = transaction.getPaymentTransaction().getPayment().getPaymentMethodIdentifier();

                if (pmIdentifier == PaymentMethodIdentifier.CC) {
                    CreditCardModel cc = (CreditCardModel) transaction.getPaymentTransaction().getPayment().getPaymentMethodInfo();

                    cardToken = cc.getCardAuth().getAuthToken();
                } else if (pmIdentifier == PaymentMethodIdentifier.EFT) {
                    ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel) transaction.getPaymentTransaction().getPayment().getPaymentMethodInfo();

                    accountNumber = eft.getAccountNumber();
                    routingNumber = eft.getRoutingNumber();
                } else {
                    throw new ValidationException("Unable to get related payments for payment method of " + pmIdentifier);
                }
            }

            APIResponseContainerModel<List<ArchivedTransactionModel>> relatedTransactions =  this.archivedTransactionQueryServices.retrieveRelatedPayments(spmId, cardToken, accountNumber, routingNumber, isFailedPending);
            List<ArchivedTransactionModel> unqualifiedTransactions = relatedTransactions.getBody();
            List<ArchivedTransactionModel> qualifiedTransactions = fullyQualifyArchivedTransactions(unqualifiedTransactions);
            relatedTransactions.setBody(qualifiedTransactions);

            return relatedTransactions;
        } catch (Exception ex) {
            throw ex;
        }
    }

    public List<TransactionModel> getFullyQualifiedTransactions(@NotEmpty List<String> originalDepositIds) {
        List<TransactionModel> transactions = new ArrayList<>();

        for (String originalDepositId : originalDepositIds) {
            // TODO: add a multi-deposit endpoint to speed up retrieval of results
            TransactionModel transaction = this.transactionQueryServices.retrieveTransaction(originalDepositId);
            if (transaction != null) {
                transactions.add(transaction);
            }
        }

        return fullyQualifyTransactions(transactions);
    }

    public List<TransactionModel> fullyQualifyTransactions(List<TransactionModel> transactions) {

        if (ObjectUtils.isEmpty(transactions)) {
            return transactions;
        }

        List<String> originalDepositIds = transactions.stream()
                .map(TransactionModel::getPaymentTransaction)
                .map(PaymentModel::getCpsTransId)
                .collect(Collectors.toList());

        if (originalDepositIds.size() == 0) {
            return transactions;
        }

        List<PaymentExceptionModel> paymentExceptions = this.creditsQueryServices.getPaymentExceptionsByOriginalDepositTransactionIds(originalDepositIds);

        for (TransactionModel transaction : transactions) {

            List<PaymentExceptionModel> associatedPaymentExceptions = paymentExceptions.stream().filter(s -> s.getOriginalTransId().equals(transaction.getPaymentTransaction().getCpsTransId())).collect(Collectors.toList());
            PaymentExceptionsMapModel peMap = transaction.getPaymentExceptions();
            peMap.setTotalPaymentExceptions(associatedPaymentExceptions.size());

            if (isEmpty(associatedPaymentExceptions)) {
                peMap.setTotalNonMisappliedPaymentExceptions(0);
                transaction.getPaymentTransaction().setRefundable(true);
                transaction.getPaymentTransaction().setPriorReturn(false);
                continue;
            }

            Map<Class<? extends PaymentExceptionModel>, List<PaymentExceptionModel>> mappedPaymentExceptions = associatedPaymentExceptions.stream()
                    .collect(Collectors.groupingBy(PaymentExceptionModel::getClass));

            List<PaymentExceptionModel> refundsPEs = mappedPaymentExceptions.get(RefundModel.class);
            List<PaymentExceptionModel> chargebacksPEs = mappedPaymentExceptions.get(CreditCardChargebackModel.class);
            List<PaymentExceptionModel> returnsPEs = mappedPaymentExceptions.get(ElectronicFundsTransferReturnModel.class);
            List<PaymentExceptionModel> misappliedPaymentsPEs = mappedPaymentExceptions.get(MisappliedPaymentRequestModel.class);

            List<RefundModel> refunds = Optional.ofNullable(refundsPEs).map(pes ->
                    pes.stream().map(s -> (RefundModel)s).collect(Collectors.toList())
            ).orElse(null);

            List<CreditCardChargebackModel> chargebacks = Optional.ofNullable(chargebacksPEs).map(pes ->
                    pes.stream().map(s -> (CreditCardChargebackModel)s).collect(Collectors.toList())
            ).orElse(new ArrayList<>());

            ElectronicFundsTransferReturnModel eftReturn = Optional.ofNullable(returnsPEs).flatMap(
                    pes -> pes.stream().map(s -> (ElectronicFundsTransferReturnModel) s).findFirst()
            ).orElse(null);

            List<MisappliedPaymentRequestModel> misappliedPayments = Optional.ofNullable(misappliedPaymentsPEs).map(pes ->
                    pes.stream().map(s -> (MisappliedPaymentRequestModel) s).collect(Collectors.toList())
            ).orElse(null);

            // set up the payment exceptions map
            peMap.setRefunds(refunds != null ? refunds : new ArrayList<>());
            peMap.setChargebacks(chargebacks != null ? chargebacks : new ArrayList<>());
            peMap.setReturns(eftReturn != null ? Collections.singletonList(eftReturn) : new ArrayList<>());
            peMap.setMisappliedPayments(misappliedPayments != null ? misappliedPayments : new ArrayList<>());

            peMap.setTotalNonMisappliedPaymentExceptions(
                    peMap.getRefunds().size() + peMap.getChargebacks().size() + peMap.getReturns().size()
            );

            determineRefundEligibility(transaction.getPaymentTransaction(), peMap);
            addRefundsToTransaction(transaction, refunds);

            transaction.setMisappliedPayments(misappliedPayments);

            if (transaction.getPaymentTransaction().getPayment().getPaymentMethodIdentifier() == PaymentMethodIdentifier.CC) {
                CreditCardModel cc = (CreditCardModel)transaction.getPaymentTransaction().getPayment().getPaymentMethodInfo();
                cc.setCardChargebacks(chargebacks);
            } else if (transaction.getPaymentTransaction().getPayment().getPaymentMethodIdentifier() == PaymentMethodIdentifier.EFT) {
                ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel)transaction.getPaymentTransaction().getPayment().getPaymentMethodInfo();
                eft.setEFTReturn(eftReturn);
            }
        }

        return transactions;
    }

    @Override
    public APIResponseContainerModel<SearchReturnModel<ChargebackTransactionModel>> retrieveChargebacks(ChargebackSearchParamsModel searchParams, Integer page, Integer pageSize) {
        try {
            if(pageSize == null){
                pageSize = Integer.parseInt(serviceConfigPropertyHelperServices.getPropertyValueWithPropertyName("query.research.maxRows"));
            }
            APIResponseContainerModel<List<CreditCardChargebackModel>> chargebacksResponse =  this.creditsQueryServices.retrieveChargebacks(searchParams, 1, pageSize);

            List<CreditCardChargebackModel> chargebacks = chargebacksResponse.getBody();

            List<ChargebackTransactionModel> chargebackTransactions = new ArrayList<>();
            if (!isEmpty(chargebacks)) {
                // Ta-da!
                List<String> depositIds = chargebacks.stream()
                        .map(CreditCardChargebackModel::getOriginalTransId)
                        .collect(Collectors.toList());

                List<TransactionModel> transactions = this.getFullyQualifiedTransactions(depositIds);
                for (int i = 0; i < transactions.size(); i++) {
                    ChargebackTransactionModel chargebackTransaction = new ChargebackTransactionModel();
                    chargebackTransaction.setTransaction(transactions.get(i));
                    chargebackTransaction.setChargeback(chargebacks.get(i));
                    chargebackTransactions.add(chargebackTransaction);
                }
            } else {
                log.info("Chargebacks search returned no results...");
                chargebackTransactions = new ArrayList<>();
            }
            boolean moreRecordsAreAvailable = false;
            if( chargebackTransactions.size() == pageSize ) {
                moreRecordsAreAvailable = true;
                chargebackTransactions.remove(pageSize - 1);
            }

            APIResponseContainerModel<SearchReturnModel<ChargebackTransactionModel>> transactionSearchReturnModel = new APIResponseContainerModel<>();
            transactionSearchReturnModel.setBody(new SearchReturnModel<>());
            transactionSearchReturnModel.getBody().setRecords(chargebackTransactions);
            transactionSearchReturnModel.getBody().setMoreRecordsAreAvailable(moreRecordsAreAvailable);

            return transactionSearchReturnModel;
        }catch (ValidationException e){
            APIResponseContainerModel<SearchReturnModel<ChargebackTransactionModel>> containerModel = new APIResponseContainerModel<>();

            containerModel.setBody(null);
            containerModel.setPage(1);
            containerModel.setPageSize(defaultPageSize);
            containerModel.setTotalResults(0);
            containerModel.setHasPrevPage(false);
            containerModel.setHasNextPage(false);
            containerModel.setMaxPage(1);

            return containerModel;
        }
        catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<UploadParseError> getChargebackParseErrors(String chargebackFileId) {
        try {
            return this.creditsQueryServices.getChargebackParseErrors(chargebackFileId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public UnprocessedRecordsFileModel getUnprocessedChargebackRecordsFile(String chargebackFileId) {
        try {
            return this.creditsQueryServices.getUnprocessedChargebackRecordsFile(chargebackFileId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean uploadChargebackFile(NewChargebackFileModel chargebackFile) {
        try {
            return this.creditsIngestServices.uploadChargebackFile(chargebackFile);
        } catch (Exception ex) {
            throw ex;
        }
    }


    @Override
    public APIResponseContainerModel<SearchReturnModel<ArchivedTransactionModel>> retrieveArchivedTransactions(TransactionSearchParamsModel searchParams, Integer page, Integer pageSize) {
        if(pageSize == null) {
            pageSize = Integer.parseInt(serviceConfigPropertyHelperServices.getPropertyValueWithPropertyName("query.research.maxRows"));
        }
        APIResponseContainerModel<List<ArchivedTransactionModel>> archivedSearchResponse;

        try {
            archivedSearchResponse = this.archivedTransactionQueryServices.retrieveTransactions(searchParams, page, pageSize);

        }
        catch (ValidationException ex) {
            APIResponseContainerModel<SearchReturnModel<ArchivedTransactionModel>> containerModel = new APIResponseContainerModel<>();

            containerModel.setBody(null);
            containerModel.setPage(1);
            containerModel.setPageSize(pageSize);
            containerModel.setTotalResults(0);
            containerModel.setHasPrevPage(false);
            containerModel.setHasNextPage(false);
            containerModel.setMaxPage(1);

            return containerModel;
        }
        catch (Exception ex) {
            throw ex;
        }
        boolean moreRecordsAreAvailable = false;
        List<ArchivedTransactionModel> archivedTransactions = archivedSearchResponse.getBody();
        if( archivedTransactions.size() == pageSize ) {
            moreRecordsAreAvailable = true;
            archivedTransactions.remove(pageSize - 1);
        }

        fullyQualifyArchivedTransactions(archivedTransactions);

        APIResponseContainerModel<SearchReturnModel<ArchivedTransactionModel>> transactionSearchReturnModel = new APIResponseContainerModel<>();
        transactionSearchReturnModel.setBody(new SearchReturnModel<>());
        transactionSearchReturnModel.getBody().setRecords(archivedTransactions);
        transactionSearchReturnModel.getBody().setMoreRecordsAreAvailable(moreRecordsAreAvailable);

        return transactionSearchReturnModel;
    }

    @Override
    public APIResponseContainerModel<SearchReturnModel<TransactionModel>> retrieveTransactions(TransactionSearchParamsModel searchParams) {
        APIResponseContainerModel<List<TransactionModel>> retrievedTransactions;
        int pageSize = Integer.parseInt(serviceConfigPropertyHelperServices.getPropertyValueWithPropertyName("query.research.maxRows"));

        try {
            retrievedTransactions = this.transactionQueryServices.retrieveTransactions(
                    searchParams,
                    1,
                    pageSize
            );
        } catch (ValidationException ex) {
            APIResponseContainerModel<SearchReturnModel<TransactionModel>> containerModel = new APIResponseContainerModel<>();

            containerModel.setBody(null);
            containerModel.setPage(1);
            containerModel.setPageSize(pageSize);
            containerModel.setTotalResults(0);
            containerModel.setHasPrevPage(false);
            containerModel.setHasNextPage(false);
            containerModel.setMaxPage(1);

            return containerModel;
        } catch (Exception ex) {
            throw ex;
        }

        boolean moreRecordsAreAvailable = false;
        List<TransactionModel> transactions = retrievedTransactions.getBody();
        if( transactions.size() == pageSize ) {
            moreRecordsAreAvailable = true;
            transactions.remove(pageSize - 1);
        }

        fullyQualifyTransactions(transactions);

        APIResponseContainerModel<SearchReturnModel<TransactionModel>> transactionSearchReturnModel = new APIResponseContainerModel<>();
        transactionSearchReturnModel.setBody(new SearchReturnModel<>());
        transactionSearchReturnModel.getBody().setRecords(transactions);
        transactionSearchReturnModel.getBody().setMoreRecordsAreAvailable(moreRecordsAreAvailable);

        return transactionSearchReturnModel;
    }

    @Override
    public List<TransactionModel> retrieveTransactions(List<String> depositIds) {
        List<TransactionModel> retrievedTransactions = retrieveTransactionsOnly(depositIds).stream().filter(el -> el != null).collect(Collectors.toList());

        if(!retrievedTransactions.isEmpty()){
            fullyQualifyTransactions(retrievedTransactions);
        }

        return retrievedTransactions;
    }

    @Override
    public List<TransactionModel> retrieveTransactionsOnly(List<String> depositIds) {
        List<TransactionModel> retrievedTransactions = new ArrayList<>();

        try {
            for (String depositId : depositIds) {
                TransactionModel transaction = this.retrieveTransaction(depositId);

                retrievedTransactions.add(transaction);
            }
        } catch (Exception e) {
            // TODO
            throw e;
        }

        return retrievedTransactions;
    }

    @Override
    public Map<String, Map<String, RefundModel>> retrieveTransactionsRefunds(List<String> depositIds) {

        Map<String, Map<String, RefundModel>> retrievedRefundsByCpsId = null;

        if (!depositIds.isEmpty()) {
            // CPS Trans ID --> { Refund ID --> Refund }
            try {
                retrievedRefundsByCpsId = creditsQueryServices.getRefundsByOriginalDepositTransactionId(depositIds);
            } catch (Exception e) {
                // TODO
                throw e;
            }
        }

        return retrievedRefundsByCpsId;
    }

    @Override
    public TransactionModel retrieveTransaction(String transactionId) {
        try {
            return this.transactionQueryServices.retrieveTransaction(transactionId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public TransactionModel retrieveTransactionByAuthId(String authId) {
        try {
            return this.transactionQueryServices.retrieveTransactionByAuthId(authId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<SearchReturnModel<TransactionModel>> retrieveReturns(ReturnSearchParamsModel searchParams) {
        try {
            APIResponseContainerModel<List<ElectronicFundsTransferReturnModel>> returnsResponse = this.creditsQueryServices.retrieveReturns(searchParams);
            List<ElectronicFundsTransferReturnModel> EFTReturns = returnsResponse.getBody();

            List<TransactionModel> transactions = retrieveTransactionsOnly(
                    EFTReturns.stream()
                        .map(ElectronicFundsTransferReturnModel::getOriginalDepositTransactionId)
                        .distinct()
                        .collect(Collectors.toList())
            );

            for (int i = 0; i < transactions.size(); i++) {
                ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel) transactions.get(i).getPaymentTransaction().getPayment().getPaymentMethodInfo();
                eft.setEFTReturn(EFTReturns.get(i));
            }

            int pageSize = Integer.parseInt(serviceConfigPropertyHelperServices.getPropertyValueWithPropertyName("query.research.maxRows"));
            boolean moreRecordsAreAvailable = false;
            if( transactions.size() == pageSize ) {
                moreRecordsAreAvailable = true;
                transactions.remove(pageSize - 1);
            }


            APIResponseContainerModel<SearchReturnModel<TransactionModel>> transactionSearchReturnModel = new APIResponseContainerModel<>();
            transactionSearchReturnModel.setBody(new SearchReturnModel<>());
            transactionSearchReturnModel.getBody().setRecords(transactions);
            transactionSearchReturnModel.getBody().setMoreRecordsAreAvailable(moreRecordsAreAvailable);

            return transactionSearchReturnModel;

        }  catch (ValidationException ex) {
            APIResponseContainerModel<SearchReturnModel<TransactionModel>> containerModel = new APIResponseContainerModel<>();

            containerModel.setBody(null);
            containerModel.setPage(1);
            containerModel.setPageSize(0);
            containerModel.setTotalResults(0);
            containerModel.setHasPrevPage(false);
            containerModel.setHasNextPage(false);
            containerModel.setMaxPage(1);

            return containerModel;
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<List<TransactionModel>> getReturnsWithExceptions(SearchReturnExceptionModel searchParam, Integer page, Integer pageSize) {
        try {
            APIResponseContainerModel<List<ElectronicFundsTransferReturnModel>> returnsResponse = this.creditsQueryServices.getReturnsWithExceptions(searchParam, page, pageSize);
            List<ElectronicFundsTransferReturnModel> EFTReturns = returnsResponse.getBody();

            List<TransactionModel> transactions = retrieveTransactionsOnly(
                    EFTReturns.stream()
                            .map(ElectronicFundsTransferReturnModel::getOriginalDepositTransactionId)
                            .distinct()
                            .collect(Collectors.toList())
            );

            transactions = transactions.stream().filter(Objects::nonNull).collect(Collectors.toList());

            for (int i = 0; i < transactions.size(); i++) {
                ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel) transactions.get(i).getPaymentTransaction().getPayment().getPaymentMethodInfo();
                eft.setEFTReturn(EFTReturns.get(i));
            }

            APIResponseContainerModel<List<TransactionModel>> response = APIResponseContainerModel.<List<TransactionModel>>builder()
                    .page(returnsResponse.getPage())
                    .pageSize(returnsResponse.getPageSize())
                    .totalResults(returnsResponse.getTotalResults())
                    .maxPage(returnsResponse.getMaxPage())
                    .hasPrevPage(returnsResponse.isHasPrevPage())
                    .hasNextPage(returnsResponse.isHasNextPage())
                    .body(transactions)
                    .build();

            return response;
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<TransactionModel> getReturnsWithExceptions(SearchReturnExceptionModel searchParam) {
        try {
            APIResponseContainerModel<List<TransactionModel>> response = this.getReturnsWithExceptions(searchParam, null, null);
            return response.getBody();
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<List<ReturnFileUploadRecordModel>> getReturnUploadHistory() {
        try {
            return this.creditsQueryServices.getReturnUploadHistory();
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean handleReturnException(String transactionId, User user, boolean markAsHandled, String notes) {
        try {
            return this.creditsIngestServices.handleReturnException(transactionId, user, markAsHandled, notes);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean uploadReturnFile(ReturnFileUploadResource returnFileUploadResource) {
        try {
            return this.creditsIngestServices.uploadReturnFile(returnFileUploadResource);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean uploadRefundFile(NewRefundFileModel refundFile) {
        try {
            return this.creditsIngestServices.uploadRefundFile(refundFile);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public UnprocessedRecordsFileModel getUnprocessedReturnRecordsFile(String returnFileId) {
        try {
            return this.creditsQueryServices.getUnprocessedReturnRecordsFile(returnFileId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public UnprocessedRecordsFileModel getUnprocessedRefundFile(String refundFileId) {
        try {
            return this.creditsQueryServices.getUnprocessedRefundFile(refundFileId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<UploadParseError> getRefundParseErrors(String refundFileId) {
        try {
            return this.creditsQueryServices.getRefundParseErrors(refundFileId);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseContainerModel<SearchReturnModel<RestrictionModel>> retrieveRestrictions(RestrictionSearchParamsModel searchParams) {
        try {
            return this.restrictionsServices.retrieveRestrictions(searchParams);
        } catch (Exception ex) {
            throw ex;
        }
    }
    @Override
    public RestrictionModel createRestriction(RestrictionRequestModel restrictionRequest) {
        try {
            return this.restrictionsServices.createRestriction(restrictionRequest);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public RestrictionModel updateRestriction(String restrictionId, RestrictionRequestModel restrictionRequest) {
        try {
            return this.restrictionsServices.updateRestriction(restrictionId, restrictionRequest);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public boolean checkAccountExists(CustomerIdentityModel customerIdentity) {
        try {
            return this.paymentHelperServices.checkAccountExists(customerIdentity);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<AccountModel> retrieveAccountInformation(CustomerIdentityModel customerIdentity) {
        try {
            return this.paymentHelperServices.retrieveAccountInformation(customerIdentity);
        } catch (Exception ex) {
            throw ex;
        }
    }

    @Override
    public APIResponseStatusModel uploadBlacklistBulkFile(String filename, String file) {
        log.debug("Raw CSV ({}):\n{}", filename, file);

        String[] lines = file.split("\\r?\\n");
        String fileHeaders = lines[0];

        List<BlacklistedGenericPaymentMethodRequestResource> resources = new ArrayList<>();

        for (int i = 1; i < lines.length; i++) {
            // check if the line is blank
            if (lines[i].replaceAll("^[,]*$", "").trim().equals("")) {
                continue;
            }

            // remove quotation marks and commas from any numbers
            lines[i] = lines[i].replaceAll(",\"(\\d+),(\\d+.?\\d*)\"", ",$1$2");

            String[] vals = lines[i].split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");

            /*
            VALUE MAP:
            0 - SPS Transaction Id
            1 - Return Reason Code
             */

            BlacklistedGenericPaymentMethodRequestResource resource = new BlacklistedGenericPaymentMethodRequestResource();
            resource.setCreationEventType(CreationEventTypeResource.MANUAL);
            // if there are errors due to missing data, this will be handled within the blacklist client so that a "failed record" entry can be created
            if (vals.length >= 1) {
                resource.setSpsTransId(vals[0]);
            }
            if (vals.length >= 2) {
                try {
                    resource.setReturnReasonCode(ReturnReasonCodeResource.valueOf(vals[1]));
                } catch (IllegalArgumentException ex) {
                    return APIResponseStatusModel.builder()
                            .success(false)
                            .errorMessage("Invalid Return Reason Code: " + vals[1])
                            .errorCode(APIResponseErrorCode.BLACKLIST_FILE_INVALID)
                            .build();
                }
            }

            resources.add(resource);
        }

        log.debug("Identified blacklist entries: {}", resources.size());

        BlacklistFileResource blacklistFile = BlacklistFileResource.builder()
                .filename(filename)
                .pmsToCreate(resources)
                .fileHeaders(fileHeaders)
                .createdByCorrelationId(RequestPropagationData.instance().getCorrelationId())
                .uploadedAt(Instant.now())
                .uploadedBy(authHandler.getCurrentUserId() + " - " + authHandler.getCurrentUser().getCombinedName())
                .build();

        blacklistServices.createBlacklistedPaymentMethodsViaBlacklistFile(blacklistFile);

        return APIResponseStatusModel.SUCCESS;
    }

    @Override
    public APIResponseContainerModel<List<BlacklistFileModel>> getBlacklistFileUploadHistory(Integer pageSize, Integer page) {
        // CS page numbers start at 1, Blacklist page numbers start at 0, always subtract one

        int offsetPage = page - 1;

        APIResponseContainerModel<List<BlacklistFileModel>> response = new APIResponseContainerModel<>();

        FileSearchResultResource<BlacklistFileResource> resources = blacklistServices.searchBlacklistFiles(pageSize, offsetPage);

        // FIXME: this will only produce an approximate number of total results
        int totalResults = resources.getPageable().getTotalPages() * pageSize;
        if (page == resources.getPageable().getTotalPages()) {
            totalResults -= pageSize + resources.getContent().size();
        }

        response.setBody(mapper.mapBlacklistFileResourcesToDomain(resources.getContent()));
        response.setPage(page);
        response.setPageSize(pageSize);
        response.setTotalResults(totalResults);
        response.setMaxPage(resources.getPageable().getTotalPages());
        response.setHasNextPage(resources.getPageable().getTotalPages() > offsetPage);
        response.setHasPrevPage(offsetPage > 0);

        return response;
    }

    @Override
    public List<UploadParseError> getBlacklistParseErrors(String blacklistFileId){
        try {
            List<FailedBlacklistCreationAttemptResource> blacklistFileErrorResources = blacklistServices.getBlacklistParseError(blacklistFileId);
            List<UploadParseError> failedBlacklistModels = mapper.mapFailedBlacklistCreationResourcesToBlacklistParseErrorModels(blacklistFileErrorResources.toArray(new FailedBlacklistCreationAttemptResource[0]));
            return failedBlacklistModels;
        }
        catch(Exception ex){
            throw ex;
        }
    }

    @Override
    public int getReturnFeeAmount(String transactionId) {
        String stateCode = "";
        try {
            stateCode = this.transactionQueryServices.getStateAbbreviationByTransactionId(transactionId);

            if(stateCode.equalsIgnoreCase("NOT_APPLICABLE")){
                return 0;
            }
        }
        catch(Exception ex){
            log.warn("Could not retrieve state abbreviation for transaction with ID: {}, setting return fee to 0", transactionId);
        }

        return stateCode.isEmpty() ? 0 : this.creditsQueryServices.getReturnFeeAmount(stateCode);
    }

    @Override
    public List<UploadParseError> getReturnParseErrors(String returnFileId) {
        try{
            return this.creditsQueryServices.getReturnParseErrors(returnFileId);
        }
        catch(Exception ex) {
            throw ex;
        }
    }

    @Override
    public List<CreditCardChargebackModel> getArchivedChargebacks(String transactionId) {
        return this.archivedTransactionQueryServices.retrieveChargebacks(transactionId);
    }

    @Override
    public ElectronicFundsTransferReturnModel getArchivedReturn(String transactionId) {
        return this.archivedTransactionQueryServices.retrieveReturn(transactionId);
    }
    @Override
    public List<MisappliedPaymentRequestModel> getArchivedMisappliedPayments(String transactionId){
        return this.archivedTransactionQueryServices.retrieveMisappliedPayments(transactionId);
    }

    @Override
    public List<String> getActiveDivisionIds() {
        return this.paymentHelperServices.getActiveDivisionIds();
    }
    
    @Override
    public List<String> getRestrictedDivisionIds() {
        return this.paymentHelperServices.getRestrictedDivisionIds();
    }

    @Override
    public List<RefundModel> getArchivedRefunds(String transactionId) {
        return this.archivedTransactionQueryServices.retrieveRefunds(transactionId);
    }

    //  utility methods
    private Map<String, RefundModel> convertRefundsToMap(List<RefundModel> refunds) {
        if (refunds == null) {
            return null;
        }

        Map<String, RefundModel> refundsMap = new HashMap<>();
        for (RefundModel refund : refunds) {
            refundsMap.put(refund.getRefundRequestId(), refund);
        }
        return refundsMap;
    }

    private void addRefundsToTransaction(TransactionModel transaction, List<RefundModel> refunds) {
        addRefundsToTransaction(transaction, convertRefundsToMap(refunds));
    }

    private void addRefundsToTransaction(TransactionModel transaction, Map<String, RefundModel> refundsById) {
        // No transaction?
        if (transaction == null) {
            return;
        }

        // No existing refunds
        if (refundsById == null) {
            transaction.setRefunds(new HashMap<>());
            return;
        }

        transaction.setRefunds(refundsById);
    }

    private void determineRefundEligibility(
            PaymentModel payment,
            PaymentExceptionsMapModel peMap
    ) {
        BigDecimal depositAmount = payment.getAmount();
        BigDecimal totalAlreadyRefunded = BigDecimal.ZERO;

        payment.setRefundable(true);

        if (peMap.getReturns().size() != 0) {
            ElectronicFundsTransferReturnModel returnObj = peMap.getReturns().get(0);
            if(returnObj.getReturnStatus() == ReturnStatus.RECOVERED && !ObjectUtils.isEmpty(returnObj.getReturnAmountCollected())
                    && returnObj.getReturnAmountCollected().intValue() > 0){
                payment.setRefundable(true);
                //Setting this priorReturn flag as CS team wants to allow refunds on a existing return
                payment.setPriorReturn(true);
            }
            else{
                payment.setRefundable(false);
            }
        } else if (peMap.getChargebacks().stream().anyMatch(s -> !ChargebackStatus.FINALIZED.equals(s.getChargebackStatus()))) {
            payment.setRefundable(false);
        }
        //SPS-2850 - Credit Services UI will no longer provide Refund button
        // where transaction has zero funds available to be refunded (ie. where transaction has Finalized (Lost) Chargeback of its full original deposit amount).
        else if (peMap.getChargebacks().stream().anyMatch(s -> ChargebackStatus.FINALIZED.equals(s.getChargebackStatus()) &&
                                                               ChargebackResult.LOST.equals(s.getChargebackResult()))) {
            payment.setRefundable(false);
        }

        // check if any incomplete misapplied payments exist
        if (peMap.getMisappliedPayments().stream().anyMatch(s ->
                !PaymentExceptionsStatus.COMPLETE.equals(s.getStatus()) &&
                !PaymentExceptionsStatus.REJECTED.equals(s.getStatus()))
        ) {
            payment.setRefundable(false);
        }

        for (RefundModel refund : peMap.getRefunds()) {
            if (refundAlreadyInProgress(refund)) {
                payment.setStatus(TransactionStatus.REFUND_IN_PROGRESS);
                payment.setRefundable(false);
                return;
            }

            if (refund.getStatus() != PaymentExceptionsStatus.PENDING && refund.getStatus() != PaymentExceptionsStatus.REJECTED) {
                totalAlreadyRefunded = totalAlreadyRefunded.add(refund.getAmount());
                // look for reversals
                BigDecimal reversalAmount = BigDecimal.ZERO;
                for (AllocationModel allocation : refund.getAllocations()) {
                    if (!ObjectUtils.isEmpty(allocation.getReversals())) {
                            for (AllocationReversalModel reversal : allocation.getReversals()) {

                        /*
                        Reversal situations which affect refundability:
                        - in progress reversal should prevent refunds
                        - rejected reversals do NOT affect the refundable amount
                        - in progress & complete reversals do affect the refundable amount
                         */

                                ReversalStatus reversalStatus = reversal.getStatus();

                                if (ReversalStatus.incompleteStatuses().contains(reversalStatus)) {
                                    payment.setRefundable(false);
                                }

                                if (reversalStatus != ReversalStatus.REJECTED) {
                                    reversalAmount = reversalAmount.add(reversal.getAmount());
                                }

                            }
                    }
                }

                totalAlreadyRefunded = totalAlreadyRefunded.subtract(reversalAmount);
            }

            if (totalAlreadyRefunded.compareTo(depositAmount) >= 0) {
                payment.setStatus(TransactionStatus.FULLY_REFUNDED);
                payment.setRefundable(false);
            } else if (totalAlreadyRefunded.compareTo(BigDecimal.ZERO) > 0) {
                payment.setStatus(TransactionStatus.PARTIALLY_REFUNDED);
            }
        }
    }

    private void determineArchivedRefundEligibility(
            PaymentModel payment,
            ArchivedPaymentExceptionsMapModel peMap
    ) {
        BigDecimal depositAmount = payment.getAmount();
        BigDecimal totalAlreadyRefunded = BigDecimal.ZERO;

        payment.setRefundable(true);

        if (peMap.getReturns().size() != 0) {
            ElectronicFundsTransferReturnModel returnObj = peMap.getReturns().get(0);
            if(returnObj.getReturnStatus() == ReturnStatus.RECOVERED && !ObjectUtils.isEmpty(returnObj.getReturnAmountCollected())
                    && returnObj.getReturnAmountCollected().intValue() > 0){
                payment.setRefundable(true);
                //Setting this priorReturn flag as CS team wants to allow refunds on a existing return
                payment.setPriorReturn(true);
            }
            else{
                payment.setRefundable(false);
            }
        } else if (peMap.getChargebacks().stream().anyMatch(s -> !ChargebackStatus.FINALIZED.equals(s.getChargebackStatus()))) {
            payment.setRefundable(false);
        }
        //SPS-2850 - Credit Services UI will no longer provide Refund button
        // where transaction has zero funds available to be refunded (ie. where transaction has Finalized (Lost) Chargeback of its full original deposit amount).
        else if (peMap.getChargebacks().stream().anyMatch(s -> ChargebackStatus.FINALIZED.equals(s.getChargebackStatus()) &&
                ChargebackResult.LOST.equals(s.getChargebackResult()))) {
            payment.setRefundable(false);
        }

        // check if any incomplete misapplied payments exist
        if (peMap.getMisappliedPayments().stream().anyMatch(s ->
                !PaymentExceptionsStatus.COMPLETE.equals(s.getStatus()) &&
                        !PaymentExceptionsStatus.REJECTED.equals(s.getStatus()))
        ) {
            payment.setRefundable(false);
        }

        for (ArchivedRefundModel refund : peMap.getRefunds()) {
            if (archivedyRefundAlreadyInProgress(refund)) {
                payment.setStatus(TransactionStatus.REFUND_IN_PROGRESS);
                payment.setRefundable(false);
                return;
            }

            if (refund.getStatus() != PaymentExceptionsStatus.PENDING && refund.getStatus() != PaymentExceptionsStatus.REJECTED) {
                totalAlreadyRefunded = totalAlreadyRefunded.add(refund.getAmount());
                // look for reversals
                BigDecimal reversalAmount = BigDecimal.ZERO;
                for (AllocationModel allocation : refund.getAllocations()) {
                    if (!ObjectUtils.isEmpty(allocation.getReversals())) {
                        for (AllocationReversalModel reversal : allocation.getReversals()) {

                        /*
                        Reversal situations which affect refundability:
                        - in progress reversal should prevent refunds
                        - rejected reversals do NOT affect the refundable amount
                        - in progress & complete reversals do affect the refundable amount
                         */

                            ReversalStatus reversalStatus = reversal.getStatus();

                            if (ReversalStatus.incompleteStatuses().contains(reversalStatus)) {
                                payment.setRefundable(false);
                            }

                            if (reversalStatus != ReversalStatus.REJECTED) {
                                reversalAmount = reversalAmount.add(reversal.getAmount());
                            }

                        }
                    }
                }

                totalAlreadyRefunded = totalAlreadyRefunded.subtract(reversalAmount);
            }

            if (totalAlreadyRefunded.compareTo(depositAmount) >= 0) {
                payment.setStatus(TransactionStatus.FULLY_REFUNDED);
                payment.setRefundable(false);
            } else if (totalAlreadyRefunded.compareTo(BigDecimal.ZERO) > 0) {
                payment.setStatus(TransactionStatus.PARTIALLY_REFUNDED);
            }
        }
    }

    private boolean refundAlreadyInProgress(RefundModel refundModel) {
        PaymentExceptionsStatus PaymentExceptionsStatus = refundModel.getStatus();
        return PaymentExceptionsStatus != PaymentExceptionsStatus.COMPLETE &&
               PaymentExceptionsStatus != PaymentExceptionsStatus.COMPLETED_EXTERNALLY &&
               PaymentExceptionsStatus != PaymentExceptionsStatus.PENDING &&
               PaymentExceptionsStatus != PaymentExceptionsStatus.REJECTED;
    }

    private boolean archivedyRefundAlreadyInProgress(ArchivedRefundModel refundModel) {
        PaymentExceptionsStatus PaymentExceptionsStatus = refundModel.getStatus();
        return PaymentExceptionsStatus != PaymentExceptionsStatus.COMPLETE &&
                PaymentExceptionsStatus != PaymentExceptionsStatus.COMPLETED_EXTERNALLY &&
                PaymentExceptionsStatus != PaymentExceptionsStatus.PENDING &&
                PaymentExceptionsStatus != PaymentExceptionsStatus.REJECTED;
    }

    private boolean isPartiallyRefunded(TransactionModel transactionModel) {
        TransactionStatus transactionStatus = transactionModel.getPaymentTransaction().getStatus();
        if (transactionStatus == TransactionStatus.REFUND_IN_PROGRESS || transactionStatus == TransactionStatus.FULLY_REFUNDED) {
            return false;
        }

        Map<String, RefundModel> refunds = transactionModel.getRefunds();

        for (RefundModel refund : refunds.values()) {
            PaymentExceptionsStatus PaymentExceptionsStatus = refund.getStatus();
            if ((PaymentExceptionsStatus == PaymentExceptionsStatus.COMPLETE || PaymentExceptionsStatus == PaymentExceptionsStatus.COMPLETED_EXTERNALLY)) {
                return true;
            }
        }

        return false;
    }

    private boolean hasNextPage(int page, int pageSize, int totalResults) {
        int endIndex = page * pageSize;

        if (endIndex >= totalResults) {
            return false;
        }
        return true;
    }

    private boolean hasPrevPage(int page) {
        if (page == 1) {
            return false;
        }
        return true;
    }

    private List<ArchivedTransactionModel> fullyQualifyArchivedTransactions(List<ArchivedTransactionModel> transactions){
        if (ObjectUtils.isEmpty(transactions)) {
            return transactions;
        }

        for (ArchivedTransactionModel transaction : transactions) {
            ArchivedPaymentExceptionsMapModel peMap = new ArchivedPaymentExceptionsMapModel();
            peMap.setRefunds(ObjectUtils.isEmpty(transaction.getRefunds()) ? new ArrayList<>() : transaction.getRefunds());
            peMap.setChargebacks(ObjectUtils.isEmpty(transaction.getChargebacks()) ? new ArrayList<>() : transaction.getChargebacks());
            peMap.setReturns(ObjectUtils.isEmpty(transaction.getReturns()) ? new ArrayList<>() : Arrays.asList(transaction.getReturns()));
            peMap.setMisappliedPayments(ObjectUtils.isEmpty(transaction.getMisappliedPayments()) ? new ArrayList<>() : transaction.getMisappliedPayments());

            peMap.setTotalPaymentExceptions(peMap.getRefunds().size() + peMap.getReturns().size() +
                                            peMap.getChargebacks().size() + peMap.getMisappliedPayments().size());

            peMap.setTotalNonMisappliedPaymentExceptions(peMap.getRefunds().size() + peMap.getReturns().size() +
                                            peMap.getChargebacks().size());

            transaction.setPaymentExceptions(peMap);

            determineArchivedRefundEligibility(transaction.getPaymentTransaction(), peMap);
        }

        return transactions;
    }

    public boolean validateMisappliedPaymentRequest(NewMisappliedPaymentRequestModel request){
        boolean valid = false;
        if(ObjectUtils.isEmpty(request))
        {
            return valid;
        }

        List<String> requestDivIds = request.getPaymentAllocations().stream().map(alloc -> alloc.getScDivId()).collect(Collectors.toList());

        Map<String, List<String>> allowedOrgDivisions = organizationDivisions.getOrganizationDivisions
                                            (authHandler.getCurrentUser().getSelectedOrganization());

        List<String> allowedDivisions = allowedOrgDivisions.get(authHandler.getCurrentUser().getSelectedOrganization());

        valid = allowedDivisions.containsAll(requestDivIds);

        return valid;
    }
    @Override
    public SearchReturnModel<ArchivedTransactionsListViewModel> retrieveArchivedTransactionsView(TransactionSearchParamsModel searchParams) {

        int pageSize = Integer.parseInt(serviceConfigPropertyHelperServices.getPropertyValueWithPropertyName("query.research.maxRows"));
        List<ArchivedTransactionsListViewModel> archivedTransactionsView = null;
        try {
            archivedTransactionsView = archivedTransactionQueryServices.retrieveTransactionsView(searchParams);
        } catch (Exception ex) {
            throw ex;
        }
        SearchReturnModel searchReturnModel = new SearchReturnModel();

        boolean moreRecordsAreAvailable = false;
        if (!archivedTransactionsView.isEmpty() && archivedTransactionsView.size() == pageSize) {
            moreRecordsAreAvailable = true;
            archivedTransactionsView.remove(pageSize - 1);
        }
        searchReturnModel.setRecords(archivedTransactionsView);

        return searchReturnModel;
    }

    @Override
    public ArchivedTransactionModel retrieveArchivedTransactionView(String transactionId ,DivisionUtility.DivisionQueryDetails divQueryDetails, Boolean invertStatus, String status) {
        try {
            return archivedTransactionQueryServices.retrieveTransactionView(transactionId, divQueryDetails, invertStatus, status);
        } catch (Exception ex) {
            throw ex;
        }
    }
}
