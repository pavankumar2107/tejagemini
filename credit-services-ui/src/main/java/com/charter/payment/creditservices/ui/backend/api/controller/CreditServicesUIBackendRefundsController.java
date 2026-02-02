package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.archive.persist.resource.MisappliedPaymentTasksResource;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.api.model.validator.permission.Permission;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.Role;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesErrorCode;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.RestError;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import com.charter.payment.creditservices.ui.backend.config.OrganizationConfiguration;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/refunds")
public class CreditServicesUIBackendRefundsController {
    public static class ExceptionUpdate {
        public boolean markAsHandled;
        public boolean markAsUndeliverable;
        public String notes;
    }

    public static class ApprovalUpdate {
        public boolean approved;
        public String notes;
    }

    private static final String EFT_NOTE = "****Payment Services –Refund initiated to customer’s bank account – allow 3-5 business days ****";
    private static final String CC_NOTE = "*** Payment Services- Electronic initiated to subs card/bank account- allow 2-3 business days***";

    private final CreditServicesOps creditServicesOps;
    private final AuthenticationHandler authHandler;
    private final int defaultPageSize;
    private final int expectedRefundFileKeys;
    private final OrganizationConfiguration organizationConfiguration;
    private final ServiceConfigPropertyHelperServices serviceConfigPropertyHelperServices;

    @Autowired
    public CreditServicesUIBackendRefundsController(
            CreditServicesOps creditServicesOps,
            AuthenticationHandler authHandler,
            CreditServicesUIBackendProperties creditServicesUIBackendProperties,
            OrganizationConfiguration organizationConfiguration, ServiceConfigPropertyHelperServices serviceConfigPropertyHelperServices
    ) {
        this.creditServicesOps = creditServicesOps;
        this.authHandler = authHandler;
        this.defaultPageSize  = creditServicesUIBackendProperties.getPagination().getDefaultPageSize();
        this.expectedRefundFileKeys = creditServicesUIBackendProperties.getExpectedRefundFileKeys();
        this.organizationConfiguration = organizationConfiguration;
        this.serviceConfigPropertyHelperServices = serviceConfigPropertyHelperServices;
    }

    @GetMapping("/{refundRequestId}/attachments")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<AttachmentModel> getAttachments(
            @PathVariable String refundRequestId
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.getAttachments(refundRequestId);
    }

    @GetMapping("/attachments/{associatedEntityId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<AttachmentModel> getAttachmentsByAssociatedEntityId(
            @PathVariable String associatedEntityId
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.getAttachmentsByAssociatedEntityId(associatedEntityId);
    }

    @GetMapping("/{refundRequestId}/attachments/{attachmentId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<byte[]> getAttachment(
            @PathVariable String refundRequestId,
            @PathVariable String attachmentId
    ) {
        setPropagationData(); // FIXME

        AttachmentDataModel attachmentData = creditServicesOps.getAttachment(refundRequestId, attachmentId);

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(HttpHeaders.CONTENT_TYPE, attachmentData.getContentTypeHeader());
        responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, attachmentData.getContentDispositionHeader());

        return new ResponseEntity<>(attachmentData.getData(), responseHeaders, HttpStatus.OK);
    }

    @PostMapping("/{refundRequestId}/attachments")
    @Permission(permission = PermissionList.CREDIT_SERVICES_REFUNDS_CREATE)
    public AttachmentModel uploadAttachment(
            @PathVariable String refundRequestId,
            @RequestHeader(value="filename") String filename,
            @RequestHeader(defaultValue = "null") String associatedEntityId,
            @RequestBody byte[] bin
    ) {
        setPropagationData(); // FIXME

        AttachmentUploadModel attachment = new AttachmentUploadModel();
        attachment.setFilename(filename);
        attachment.setAssociatedEntityId(associatedEntityId);
        attachment.setData(Base64.getEncoder().encodeToString(bin));

        return creditServicesOps.uploadAttachment(refundRequestId, attachment);
    }

    @PutMapping("/{refundRequestId}/attachments/{attachmentId}/comments")
    @Permission(permission = PermissionList.CREDIT_SERVICES_REFUNDS_UPDATE)
    public LogModel editAttachmentNotes(
            @PathVariable String refundRequestId,
            @PathVariable String attachmentId,
            @RequestBody String comments
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.editAttachmentComment(refundRequestId, attachmentId, comments);
    }

    @GetMapping("/{refundRequestId}/logs")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<LogModel> getLogs(
            @PathVariable String refundRequestId
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.getLogs(refundRequestId);
    }

    @PostMapping("/{refundRequestId}/logs")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public LogModel createLog(
            @PathVariable String refundRequestId,
            @RequestBody LogModel log
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.addRefundRequestLog(refundRequestId, log);
    }

    @GetMapping("/tasks")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<RefundTransactionModel>> getMyTasks(
            @RequestParam(defaultValue = "TODO") TaskStatus status,
            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection,

            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME

        APIResponseContainerModel<List<RefundTransactionModel>> refundTransactionModels = creditServicesOps.getRefundsAssociatedWithCurrentUser(status, page, defaultPageSize);
        return refundTransactionModels;
    }

    @GetMapping("/exceptions")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<RefundTransactionModel>> getExceptions(
            @RequestParam(defaultValue = "UNHANDLED") ExceptionStatus status,
            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection,

            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME

        APIResponseContainerModel<List<RefundTransactionModel>> refundTransactionModels = creditServicesOps.getRefundsWithExceptions(status, page, defaultPageSize);
        return refundTransactionModels;
    }

    @GetMapping("/exceptions/export")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> exportExceptions(@RequestParam(defaultValue = "UNHANDLED") ExceptionStatus status) {
        setPropagationData(); // FIXME

        @lombok.Data
        class ExportedExceptionRecord {
            public String exceptionId;
            public String refundTransactionId;
            public String exceptionDate;
            public String originalTransactionId;
            public String originalTransactionDate;
            public String originalTransactionscDivId;
            public String originalTransactionBan;
            public String originalTransactionBiller;
            public String exceptionAssignedTo;
            public String paymentAmount;
            public String refundAmount;
            public String exceptionCode;
            public String exceptionReason;
            public String handled;
            public String handledNotes;
        }

        try {
            boolean featureFlag = serviceConfigPropertyHelperServices.isFeatureEnable(FeatureFlagConstants.CHASE_ONLINE_FEATURE_CODE);

            //Common code
            //set file name and content type
            String filename = "exceptions.csv";

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/csv");
            responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);

            //create a list of exception lists
            List<List<String>> exceptions = new ArrayList<>();

            Field[] fields = ExportedExceptionRecord.class.getDeclaredFields();
            List<String> headers = new ArrayList<>();
            for (Field field : fields) {
                if (field.getName().equals("this$0")) {
                    continue;
                }
                headers.add(field.getName());
            }
            exceptions.add(headers);
            //Common code

            if(featureFlag)
            {
                List<RefundTasksResource> refundTasksResources = creditServicesOps.getArchivedRefundExceptions(status);

                for(RefundTasksResource refundTask : refundTasksResources)
                {
                    ExportedExceptionRecord ex = new ExportedExceptionRecord();
                    ex.setRefundTransactionId(
                            !ObjectUtils.isEmpty(refundTask.getRefundTransId()) ? refundTask.getRefundTransId() : "Not Found");
                    ex.setExceptionId(refundTask.getRefundRequestId());
                    ex.setOriginalTransactionId(refundTask.getOriginalDepositTransId());

                    ex.setOriginalTransactionscDivId(refundTask.getSpectrumCoreDivisionId());
                    ex.setOriginalTransactionBan("=\"\""+refundTask.getBillingAccountNumber() + "\"\"");
                    ex.setOriginalTransactionBiller(refundTask.getBillerInstance());
                    ex.setExceptionAssignedTo(
                            (!ObjectUtils.isEmpty(refundTask.getUserId()) && !(ObjectUtils.isEmpty(refundTask.getAssignedTo())))
                                    ? refundTask.getUserId() + " | " +refundTask.getAssignedTo() :  "UNASSIGNED");
                    ex.setPaymentAmount(refundTask.getDepositAmount().toString());
                    ex.setRefundAmount(refundTask.getAmount().toString());
                    ex.setOriginalTransactionDate(refundTask.getOrigDepositDate().toString());
                    ex.setExceptionDate(refundTask.getCreatedAt().toString());
                    ex.setExceptionCode("EFT_ACCOUNT_CLOSED"); //This is defaulted in the code in mapper
                    ex.setExceptionReason(refundTask.getExceptionFailureReasonMessage());
                    ex.setHandled(refundTask.getResolved() ? "YES" : "NO" );
                    ex.setHandledNotes("NOT YET IMPLEMENTED");


                    List<String> exception = new ArrayList<>();
                    for (Field field : fields) {
                        if (field.getName().equals("this$0")) {
                            continue;
                        }
                        String fieldName = field.getName();
                        Method getter = ExportedExceptionRecord.class.getMethod("get" + fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1));
                        Object value = getter.invoke(ex);
                        exception.add(value != null ? value.toString() : "");
                    }
                    exceptions.add(exception);
                }
            }
            else{
                APIResponseContainerModel<List<RefundTransactionModel>> refundTransactions = creditServicesOps.getRefundsWithExceptions(status, null, null);

                for (RefundTransactionModel refundTransaction : refundTransactions.getBody()) {
                    ExportedExceptionRecord ex = new ExportedExceptionRecord();

                    refundTransaction.getRefund().getRefundAttempts().sort(Comparator.comparing(RefundAttemptModel::getSubmittedTimestamp));
                    List<RefundAttemptModel> refundAttempts = refundTransaction.getRefund().getRefundAttempts();
                    if (refundAttempts.size() > 0) {
                        ex.setRefundTransactionId(refundAttempts.get(refundAttempts.size() - 1).getRefundTransactionId());
                    } else {
                        ex.setRefundTransactionId("Not found");
                    }
                    ex.setExceptionId(refundTransaction.getRefund().getRefundRequestId());
                    ex.setOriginalTransactionId(refundTransaction.getTransaction().getPaymentTransaction().getCpsTransId());
                    int exceptionCount = refundTransaction.getRefund().getExceptions().size();

                    if (exceptionCount > 0) {
                        RefundExceptionModel currentException = refundTransaction.getRefund().getExceptions().get(exceptionCount - 1);

                        ex.setExceptionDate(currentException.getRefundExceptionTimestamp().toString());
                        ex.setOriginalTransactionDate(refundTransaction.getTransaction().getPaymentTransaction().getTimestamp().toString());
                        ex.setOriginalTransactionscDivId(refundTransaction.getTransaction().getPaymentTransaction().getAllocations().get(0).getScDivId());
                        ex.setOriginalTransactionBan("=\"\""+refundTransaction.getTransaction().getPaymentTransaction().getAllocations().get(0).getBan() + "\"\"");
                        ex.setOriginalTransactionBiller(refundTransaction.getTransaction().getPaymentTransaction().getAllocations().get(0).getBillerInstanceId());
                        if (!ObjectUtils.isEmpty(refundTransaction.getRefund().getAssignedTo())) {
                            ex.setExceptionAssignedTo(refundTransaction.getRefund().getAssignedTo().getUserId() + " | " +
                                    refundTransaction.getRefund().getAssignedTo().getName().getCombinedName());
                        } else {
                            ex.setExceptionAssignedTo("UNASSIGNED");
                        }
                        ex.setPaymentAmount(refundTransaction.getTransaction().getPaymentTransaction().getAmount().toString());
                        ex.setRefundAmount(refundTransaction.getRefund().getAmount().toString());
                        ex.setExceptionCode(currentException.getRefundExceptionCode().name());
                        ex.setExceptionReason(currentException.getRefundExceptionMessage());
                        ex.setHandled(currentException.getRefundExceptionHandled() ? "YES" : "NO");
                        ex.setHandledNotes("NOT YET IMPLEMENTED");
                    } else {
                        ex.setExceptionDate("NO EXCEPTION FOUND");
                    }

                    List<String> row = new ArrayList<>();
                    for (Field field : fields) {
                        if (field.getName().equals("this$0")) {
                            continue;
                        }
                        try {
                            Method m = ExportedExceptionRecord.class.getMethod("get" + field.getName().substring(0, 1).toUpperCase() + field.getName().substring(1));
                            row.add((String) m.invoke(ex));
                        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                            row.add("FAILED TO RESOLVE DATA");
                        }
                    }
                    exceptions.add(row);
                }
            }

            StringBuilder csv = new StringBuilder();
            for (List<String> exception : exceptions) {
                for (String ex : exception) {
                    csv.append('"').append(ex).append('"').append(",");
                }
                if (csv.length() > 0) {
                    csv.setLength(csv.length() - 1);
                }
                csv.append("\r\n");
            }

            return new ResponseEntity<>(csv.toString(), responseHeaders, HttpStatus.OK);
        } catch (Exception ex) {

            HttpHeaders responseHeaders = new HttpHeaders();
            responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/html");
            return new ResponseEntity<>("<pre>Error! Unable to export refund exceptions. Error message: " + ex.getMessage() + "</pre>", responseHeaders, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{refundRequestId}/exceptions")
    @Permission(permission = PermissionList.CREDIT_SERVICES_REFUNDS_HANDLE_EXCEPTION)
    public APIResponseStatusModel updateException(
            @PathVariable String refundRequestId,
            @RequestBody ExceptionUpdate exceptionUpdate
    ) {
        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();
        status.success = creditServicesOps.handleRefundException(refundRequestId, exceptionUpdate.markAsHandled, exceptionUpdate.markAsUndeliverable, exceptionUpdate.notes);;
        return status;
    }

    @GetMapping("/approvals")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<RefundTransactionModel>> getApprovals(
            @RequestParam(defaultValue = "PENDING") ApprovalStatus status,
            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection,

            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME

        APIResponseContainerModel<List<RefundTransactionModel>> refundTransactionModels = creditServicesOps.getRefundsWithPendingApprovals(status, page, defaultPageSize);
        return refundTransactionModels;
    }

    @PutMapping("/{refundRequestId}/approvals")
    @Permission(permission = PermissionList.CREDIT_SERVICES_REFUNDS_HANDLE_APPROVAL)
    public APIResponseStatusModel updateApproval(
            @PathVariable String refundRequestId,
            @NotNull @RequestBody ApprovalUpdate approvalUpdate
    ) {
        log.info("Updating approval: {}, Approved: {}, Notes: {}", refundRequestId, approvalUpdate.approved, approvalUpdate.notes);

        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();
        status.success = creditServicesOps.handleRefundApproval(refundRequestId, approvalUpdate.approved, approvalUpdate.notes);
        return status;
    }

    @PutMapping("/{refundRequestId}/approvals/revise")
    @Permission(permission = PermissionList.CREDIT_SERVICES_REFUNDS_HANDLE_REJECTED_APPROVAL)
    public APIResponseStatusModel reviseRejectedApproval(
            @PathVariable String refundRequestId,
            @RequestBody RefundModel refund
    ) {
        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();
        status.success = creditServicesOps.handleRefundRevision(refundRequestId, refund);
        return status;
    }

    @DeleteMapping("/{refundRequestId}")
    public APIResponseStatusModel deletePendingRefundRequest(
            @PathVariable String refundRequestId
    ) {
        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();
        status.success = creditServicesOps.deleteRefundRequest(refundRequestId);
        return status;
    }

    @PostMapping("/{refundRequestId}/reverse")
    public RefundReversalModel submitRefundReversal(
            @PathVariable String refundRequestId,
            @RequestParam(value = "reversal") String rawReversal,
            @RequestParam(value = "attachments", required = false) List<MultipartFile> attachments
    ) {
        setPropagationData(); // FIXME

        ObjectMapper mapper = new ObjectMapper();
        RefundReversalModel reversal;
        try {
            reversal = mapper.readValue(rawReversal, RefundReversalModel.class);
        } catch (JsonProcessingException ex) {
            throw new ValidationException("Unable to deserialize refund reversal");
        }

        RefundModel refund = creditServicesOps.getRefund(refundRequestId);
        if (refund != null) {
            // determine if full or partial reversal
            if (refund.getAmount().compareTo(reversal.sumAllocations()) > 0) {
                // partial reversal
                ensureCurrentUserHasPartialRefundReversalPrivs();
            } else {
                // full reversal
                ensureCurrentUserHasFullRefundReversalPrivs();
            }
        } else {
            throw new ValidationException("The Payment Exception ID: " + refundRequestId + " does not correspond to a RefundRequest");
        }

        // create the reversal first
        RefundReversalModel createdReversal = creditServicesOps.submitRefundReversalRequest(reversal, refundRequestId);

        // upload any attachments next
        if (attachments != null && attachments.size() > 0) {
            String associatedEntityId = createdReversal.getReversalId();

            for (MultipartFile file : attachments) {
                try {
                    uploadAttachment(refundRequestId, file.getOriginalFilename(), associatedEntityId, file.getBytes());
                } catch (IOException ex) {
                    // suppress -- there is really no reason we wouldn't be able to read bytes from memory
                }
            }
        }

        return createdReversal;
    }

    @PostMapping("/{refundRequestId}/approveReversal")
    @Permission(permission = PermissionList.CREDIT_SERVICES_REFUNDS_HANDLE_APPROVAL)
    public RefundReversalModel approveRefundReversal(
            @PathVariable String refundRequestId,
            @RequestBody RefundReversalModel reversal,
            @RequestHeader(value="approved") boolean approved
    ) {
        setPropagationData(); // FIXME


        RefundReversalModel approvedReversal = creditServicesOps.approveRefundReversalRequest(reversal, refundRequestId, reversal.getNotes(), approved);

        return approvedReversal;
    }

    @GetMapping("/archived/{transactionId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<RefundModel> getArchivedRefunds(
            @PathVariable String transactionId
    ) {
        setPropagationData(); // FIXME

        return this.creditServicesOps.getArchivedRefunds(transactionId);
    }

    @PostMapping("/ingest")
    @Permission(permission = PermissionList.CREDIT_SERVICES_REFUNDS_CREATE)
    public APIResponseStatusModel generateAutomaticRefundsFromRefundsFile(
            @RequestHeader(value="filename") String filename,
            @RequestBody String csv 
            ) {
        log.info("Raw Refunds CSV ({}):\n{}", filename, csv);
        setPropagationData(); // FIXME

        String[] lines = csv.split("\\r?\\n");
        String[] keys = lines[0].split(",");
        if (ObjectUtils.isEmpty(keys) || (keys.length != expectedRefundFileKeys)) {
            APIResponseStatusModel status = new APIResponseStatusModel();
            status.success = false;
            status.errorCode = APIResponseErrorCode.KEYS_MISSING;
            status.errorMessage = String.format("Expected " + expectedRefundFileKeys + " keys, found "+ keys.length);
            return status;
        }
        String fileHeaders = "SUB_ACCT_NO_SBB,PMT_TRAN_ID_MON,CUST_ACCT_NO_SBB,LS_PAY_AMT_SBB,CUR_BAL_SBB,LS_PAYMENT_TYPE,PAYMENTTYPE,RES_NAME_SBB";

        List<RefundModel> refunds = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            if(lines[i].trim().matches("^,*$"))
                continue;

            String[] vals = lines[i].split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");

            // remove quotation marks, brackets and dollar signs from input file text
            List<String> replacedVals = new ArrayList<>();
            Arrays.stream(vals).forEach(
                    value -> replacedVals.add(
                        value
                            .replace("\"", "")
                            .replace("$", "")
                            .replace("(", "")
                            .replace(")", "")
                    )
            );

            vals = replacedVals.toArray(new String[0]);
            // Skip row with no data
            if(ObjectUtils.isEmpty(vals)) continue;
            // Skip rows where the number of data fields doesn't match the number of keys
            // This signifies a parsing error or delimiter error, or just plain bad data...
            if (vals.length != keys.length) {
                log.warn("Number of data fields for line {} doesn't match number of key fields, # valuess: {}, # keys: {}", i, vals.length, keys.length);
            }
            RefundModel refund = new RefundModel();
            Map<String, String> mapped_csv = new HashMap<>();
            for (int j = 0; j < vals.length; j++) {
                if (!ObjectUtils.isEmpty(vals[j])) {
                    mapped_csv.put(keys[j], vals[j].trim());
                }
            }

            refund.setPaymentType(mapped_csv.get("PAYMENT_TYPE"));
            refund.setOriginalTransId(mapped_csv.get("PYMT_TRAN_ID"));
            refund.setOriginalLine(lines[i]);
            refund.setLineNumber(i+1);
            refund.setAmount(new BigDecimal(mapped_csv.get("REFUND_AMOUNT")));
            refund.setRequestType(RefundRequestType.AUTO_INGESTED_FROM_TMS);
            String refundFileReasonCode = mapped_csv.get("REASON_CODE").trim().replace(" ", "_");
            refund.setReasonCode(RefundReasonCode.valueOf(refundFileReasonCode));

            /*
            SPS-213:
            automated refunds must be not be issued against transactions which have been
            re-allocated (misapplied) to another account, so we must now send the target
            billing account number to ensure we are issuing the refund to the intended
            customer
            */
            refund.setTargetBillingAccountNumber(mapped_csv.get("BILLING_ACCOUNT_NUMBER"));
            refund.setTargetDivisionId(mapped_csv.get("DIVISION_ID"));

            /*
                SPS-3702 - It is possible for a refund file to have both Reach and Non-reach records &
                if we use the orgConfig refundthreshold value specific to org, it is causing
                unexpected behavior. So defaulting the orgConfigs to Core as Reach (RCH.001) refunds
                  should be set to PENDING_APPROVAL by default
            */
            OrganizationConfiguration.OrgConfigs orgConfigs = organizationConfiguration.getOrganizationConfigurations("Core");

            if (refund.getTargetDivisionId().equals("RCH.001")) {
                log.info("Refund request for REACH division. Requiring approval regardless of amount.",
                        refund.getAmount());
                refund.setStatus(PaymentExceptionsStatus.PENDING_APPROVAL);
            } else if (orgConfigs.getRefundApprovalThreshold().compareTo(refund.getAmount()) <= 0) {
                    log.info("RefundRequest of amount ${} is greater than approval threshold of ${}... Setting to PENDING_APPROVAL",
                            refund.getAmount(), orgConfigs.getRefundApprovalThreshold());
                    refund.setStatus(PaymentExceptionsStatus.PENDING_APPROVAL);
            }

            if ("CREDIT_CARD".equalsIgnoreCase(mapped_csv.get("REFUND_TYPE")))
                refund.setNotes(CC_NOTE);
            else // works for EFT and for Standard since Standard is a Checking account
                refund.setNotes(EFT_NOTE);

            refunds.add(refund);
        }

        APIResponseStatusModel status = new APIResponseStatusModel();

        Date now = new Date();
        String date = new SimpleDateFormat("MM-dd-yyyy").format(now);
        long timestamp = now.getTime();

        NewRefundFileModel refundFile = new NewRefundFileModel();
        refundFile.setUploadedBy(this.authHandler.getCurrentUser());
        refundFile.setFilename(filename);
        refundFile.setFileHeaders(fileHeaders);
        refundFile.setRefunds(refunds);

        try {
            if (!ObjectUtils.isEmpty(refunds)) {
                status.success = creditServicesOps.uploadRefundFile(refundFile);
            } else {
                status.success = false;
                status.errorCode = APIResponseErrorCode.UPLOAD_EMPTY_DATASET;
                status.errorMessage = "Empty dataset after parsing.  No data to send.";
            }
        } catch (RestError ex) {
            CreditServicesErrorCode errorCode =  ex.getErrorCode();
            if (errorCode == CreditServicesErrorCode.DUPLICATE_UPLOAD_ERROR) {
                status.success = false;
                status.errorCode = APIResponseErrorCode.UPLOAD_DUPLICATE_FILE_ERROR;
                status.errorMessage = "File uploaded has the same name as one already in the datastore";
            } else {
                status.success = false;
                status.errorCode = APIResponseErrorCode.UNHANDLED_ERROR;
                status.errorMessage = ex.getMessage();
            }
        }

        return status;
    }


    @GetMapping("/files/{refundFileId}/unprocessed")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> getUnprocessedRefundFile(
            @PathVariable String refundFileId
    ) {
        setPropagationData(); // FIXME

        UnprocessedRecordsFileModel unprocessedRefundsFile = creditServicesOps.getUnprocessedRefundFile(refundFileId);

        String filename = FilenameUtils.removeExtension(unprocessedRefundsFile.getFilename()) + "-unprocessed.csv";

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/csv");
        responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);

        StringBuilder csv = new StringBuilder();
        for (String row : unprocessedRefundsFile.getData()) {
            csv.append(row).append("\r\n");
        }

        return new ResponseEntity<>(csv.toString(), responseHeaders, HttpStatus.OK);
    }

    @GetMapping("/files/{refundFileId}/errors")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<UploadParseError> getRefundParseErrors(@PathVariable String refundFileId) {
        setPropagationData(); // FIXME

        List<UploadParseError> refundParseErrors = creditServicesOps.getRefundParseErrors(refundFileId);

        return refundParseErrors;
    }

    @GetMapping("/files")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<RefundFileUploadRecordModel>> getRefundFiles(
            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME

        APIResponseContainerModel<List<RefundFileUploadRecordModel>> response = this.creditServicesOps.getRefundUploadHistory(page, this.defaultPageSize);
        List<RefundFileUploadRecordModel> refundUploadRecords = response.getBody();

        return response;
    }

    @GetMapping("/archived/refund-mytasks")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<RefundTasksResource> getArchivedRefundMyTasks(@RequestParam(defaultValue = "TODO") TaskStatus status) {
        setPropagationData(); // FIXME

        return this.creditServicesOps.getArchivedRefundMyTasks(status);
    }

    @GetMapping("/archived/refund-approvals")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<RefundTasksResource> getArchivedRefundApprovals(@RequestParam(defaultValue = "UNHANDLED") ApprovalStatus status) {
        setPropagationData(); // FIXME

        return this.creditServicesOps.getArchivedRefundPendingApprovals(status);
    }

    @GetMapping("/archived/refund-exceptions")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<RefundTasksResource> getArchivedRefundExceptions(@RequestParam(defaultValue = "UNHANDLED") ExceptionStatus status) {
        setPropagationData(); // FIXME

        return this.creditServicesOps.getArchivedRefundExceptions(status);
    }

    private void setPropagationData() {
        RequestPropagationData.instance().setUserId(authHandler.getCurrentUserId()); // FIXME
        RequestPropagationData.instance().setClientId("CREDIT-SERVICES-UI");
        RequestPropagationData.instance().setCorrelationId(UUID.randomUUID().toString());
    }

    private void ensureCurrentUserIsPrivileged() {
        if (authHandler.currentUserIsPrivileged()) return;
        throw new AccessDeniedException("Only supervisors can access this resource.");
    }

    private void ensureCurrentUserHasPartialRefundReversalPrivs() {
        User user = authHandler.getCurrentUser();
        if (Collections.disjoint(user.getPermissions(), Arrays.asList(PermissionList.CREDIT_SERVICES_REFUNDS_PARTIAL_REVERSAL.value))) {
            throw new AccessDeniedException("Current user does not have the privileges to access this resource.");
        }
    }

    private void ensureCurrentUserHasFullRefundReversalPrivs() {
        User user = authHandler.getCurrentUser();
        if (Collections.disjoint(user.getPermissions(), Arrays.asList(PermissionList.CREDIT_SERVICES_REFUNDS_FULL_REVERSAL.value))) {
            throw new AccessDeniedException("Current user does not have the privileges to access this resource.");
        }
    }
}
