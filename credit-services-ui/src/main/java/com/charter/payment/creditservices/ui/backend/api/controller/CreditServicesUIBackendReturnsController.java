package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.api.model.validator.permission.Permission;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.Role;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerationStatus;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerator;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesErrorCode;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.RestError;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.ReturnFileUploadResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.ReturnSourceResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.ReturnTypeResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Min;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.springframework.util.ObjectUtils.isEmpty;
import java.time.ZonedDateTime;
@Slf4j
@RestController// TODO: Better endpoint (e.g. "/credit-services/v1/")
@RequestMapping("/api/returns")
public class CreditServicesUIBackendReturnsController {

    public static class ExceptionUpdate {
        public boolean markAsHandled;
        public String notes;
    }

    private final CreditServicesOps creditServicesOps;
    private final AuthenticationHandler authHandler;
    private final ReportGenerator reportGenerator;
    private final CreditServicesUIBackendProperties properties;
    private  final DivisionUtility divisionUtility;

    public CreditServicesUIBackendReturnsController(
        CreditServicesOps creditServicesOps,
        AuthenticationHandler authHandler,
        CreditServicesUIBackendProperties creditServicesUIBackendProperties,
        ReportGenerator reportGenerator,
        DivisionUtility divisionUtility) {
        this.creditServicesOps = creditServicesOps;
        this.authHandler = authHandler;
        this.properties  = creditServicesUIBackendProperties;
        this.reportGenerator = reportGenerator;
        this.divisionUtility = divisionUtility;
    }

    @GetMapping("")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<SearchReturnModel<TransactionModel>> getReturns(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "sps_trans_id", required = false) String spsTransId,

            @RequestParam(value = "date_range_created_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeToCreated,
            @RequestParam(value = "date_range_created_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFromCreated,

            @RequestParam(value = "amount", required = false) @Min(0) BigDecimal amount,
            @RequestParam(value = "amount_to", required = false) @Min(0) BigDecimal amountRangeTo,
            @RequestParam(value = "amount_comparison", required = false) String amountComparisonOperator,
            @RequestParam(value = "last4", required = false) String last4,
            @RequestParam(value = "payment_method_type", required = false) String paymentMethodType,
            @RequestParam(value = "status", required = false) List<ReturnStatus> status,

            @RequestParam(value = "reason", required = false) String reason,

            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection
    ) {
        // get search params
        ReturnSearchParamsModel searchParams = new ReturnSearchParamsModel(
                isEmpty(spectrumCoreDivisionId) ? divisionUtility.getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization())
                        : divisionUtility.getDivisionQueryDetailsForDivision(authHandler.getCurrentUser().getSelectedOrganization(),spectrumCoreDivisionId),
            isEmpty(billingAccountNumber) ? null : billingAccountNumber,
            isEmpty(spsTransId) ? null : spsTransId,
            dateRangeToCreated,
            dateRangeFromCreated,
            isEmpty(amount) ? null : amount,
            isEmpty(amountRangeTo) ? null : amountRangeTo,
            AmountComparator.fromResource(amountComparisonOperator),
            isEmpty(last4) ? null : last4,
            PaymentMethodType.fromResource(paymentMethodType),
            isEmpty(status) ? new ArrayList<>() : status,
            isEmpty(reason) ? null : reason,
            isEmpty(sortBy) ? null : sortBy,
            isEmpty(sortDirection) ? null : sortDirection
        );

        APIResponseContainerModel<SearchReturnModel<TransactionModel>> transactions = creditServicesOps.retrieveReturns(searchParams);
        return transactions;
    }

    @GetMapping("/exceptions")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<TransactionModel>> getExceptions(
            @RequestParam(defaultValue = "UNHANDLED") ExceptionStatus status
    ) {
        SearchReturnExceptionModel searchParam  = new SearchReturnExceptionModel(status,divisionUtility.getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization()));
        APIResponseContainerModel<List<TransactionModel>> transactions = creditServicesOps.getReturnsWithExceptions(searchParam, null, null);
        return transactions;
    }

    @PutMapping("/exceptions/{transactionId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_RETURNS_HANDLE_EXCEPTION)
    public APIResponseStatusModel handleException(
            @PathVariable String transactionId,
            @RequestBody ExceptionUpdate exceptionUpdate
    ) {

        APIResponseStatusModel status = new APIResponseStatusModel();
        status.success = creditServicesOps.handleReturnException(transactionId, this.authHandler.getCurrentUser(), exceptionUpdate.markAsHandled, exceptionUpdate.notes);
        return status;
    }

    @GetMapping("/exceptions/export")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> exportExceptions(
            @RequestParam(defaultValue = "UNHANDLED") ExceptionStatus status
    ) {
        @lombok.Data
        class ExportedExceptionRecord {
            public String exceptionId;
            public String exceptionDate;
            public String originalTransactionId;
            public String originalTransactionDate;
            public String originalTransactionscDivId;
            public String originalTransactionBan;
            public String originalTransactionBiller;
            public String exceptionAssignedTo;
            public String paymentAmount;
            public String handled;
            public String handledNotes;
        }

        SearchReturnExceptionModel searchParam = new SearchReturnExceptionModel(status,divisionUtility.getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization()));

        List<TransactionModel> transactions = creditServicesOps.getReturnsWithExceptions(searchParam);

        //set file name and content type
        String filename = "returns-exceptions.csv";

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

        for (TransactionModel transaction : transactions) {
            ExportedExceptionRecord ex = new ExportedExceptionRecord();
            ex.setExceptionId(transaction.getPaymentTransaction().getCpsTransId());
            ex.setOriginalTransactionId(transaction.getPaymentTransaction().getCpsTransId());

            // check transaction type
            if (transaction.getPaymentTransaction().getPayment().getPaymentMethodIdentifier() == PaymentMethodIdentifier.EFT) {
                ElectronicFundsTransferModel eft = (ElectronicFundsTransferModel) transaction.getPaymentTransaction().getPayment().getPaymentMethodInfo();
                if (eft.getEFTReturn() != null) {
                    ElectronicFundsTransferReturnModel EFTReturn = eft.getEFTReturn();

                    ex.setExceptionDate(EFTReturn.getReturnTimestamp().toString());
                    ex.setOriginalTransactionDate(transaction.getPaymentTransaction().getTimestamp().toString());
                    ex.setOriginalTransactionscDivId(transaction.getPaymentTransaction().getAllocations().get(0).getScDivId());
                    ex.setOriginalTransactionBan("=\"\"" + transaction.getPaymentTransaction().getAllocations().get(0).getBan() + "\"\"" );
                    ex.setOriginalTransactionBiller(transaction.getPaymentTransaction().getAllocations().get(0).getBillerInstanceId());

                    if (!ObjectUtils.isEmpty(EFTReturn.getException().getHandledBy())) {
                        ex.setExceptionAssignedTo(EFTReturn.getException().getHandledBy().getUserId() + " | " +
                                EFTReturn.getException().getHandledBy().getName().getCombinedName());
                    } else {
                        ex.setExceptionAssignedTo("UNASSIGNED");
                    }

                    ex.setPaymentAmount(transaction.getPaymentTransaction().getAmount().toString());
                    ex.setHandled(EFTReturn.getException().isHandled() ? "YES" : "NO");
                    ex.setHandledNotes(EFTReturn.getException().getHandledNotes());
                } else {
                    ex.setExceptionDate("NO EXCEPTION FOUND");
                }
            }


            List<String> row = new ArrayList<>();
            for (Field field : fields) {
                if (field.getName().equals("this$0")) {
                    continue;
                }
                try {
                    Method m = ExportedExceptionRecord.class.getMethod("get" + field.getName().substring(0, 1).toUpperCase() + field.getName().substring(1));
                    row.add((String)m.invoke(ex));
                } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
                    row.add("FAILED TO RESOLVE DATA");
                }
            }
            exceptions.add(row);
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
    }

    @PostMapping("/ingestFile")
    @Permission(permission = PermissionList.CREDIT_SERVICES_RETURNS_CREATE)
    public APIResponseStatusModel ingestReturnFile(
            @RequestHeader(value="filename") String filename,
            @RequestBody String csv
    ) {
        log.info("Raw CSV ({}):\n{}", filename, csv);

        String[] lines = csv.split("\\r?\\n");
        String[] keys = lines[0].split(",");
        String fileHeaders = lines[0];

        List<Map<String, Object>> parsed_csv = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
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
            vals = replacedVals.toArray(new String[replacedVals.size()]);
            // Skip row with no data
            if(ObjectUtils.isEmpty(vals)) continue;
            Map<String, Object> mapped_csv = new HashMap<>();
            mapped_csv.put("providerAttributes", new HashMap<String, String>());
            for (int j = 0; j < vals.length; j++) {
                if (!ObjectUtils.isEmpty(vals[j])) {
                    if (keys[j].matches("^[adc]_.+")) {
                        @SuppressWarnings("unchecked")
                        Map<String, String> providerAttributesMap = (Map<String, String>)mapped_csv.get("providerAttributes");
                        providerAttributesMap.put(keys[j], vals[j]);
                    } else {
                        mapped_csv.put(keys[j], vals[j].trim());
                    }
                }
            }
            mapped_csv.put("originalLine", lines[i]);
            mapped_csv.put("returnSource", ReturnSourceResource.FORTE_SUCCESS);
            mapped_csv.put("returnType", ReturnTypeResource.NSF);

            parsed_csv.add(mapped_csv);
        }

        log.info("Parsed CSV ({}):\n{}", filename, ObjectFormatter.formatToJson(parsed_csv));

        APIResponseStatusModel status = new APIResponseStatusModel();

        ReturnFileUploadResource returnFileUploadResource = new ReturnFileUploadResource();
        returnFileUploadResource.setFilename(filename);
        returnFileUploadResource.setUser(this.authHandler.getCurrentUser());
        returnFileUploadResource.setFileHeaders(fileHeaders);
        returnFileUploadResource.setReturns(parsed_csv);
        returnFileUploadResource.setReturnSource(ReturnSourceResource.FORTE_SUCCESS);

        try {
            status.success = creditServicesOps.uploadReturnFile(returnFileUploadResource);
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

    @PostMapping("/ingest")
    @Permission(permission = PermissionList.CREDIT_SERVICES_RETURNS_CREATE)
    public APIResponseStatusModel ingestSingleReturn(
            @RequestBody ElectronicFundsTransferReturnModel eftReturn
    ) {
        setPropagationData(); // FIXME

        Date now = new Date();
        String date = new SimpleDateFormat("MM-dd-yyyy").format(now);
        long timestamp = now.getTime();

        APIResponseStatusModel status = new APIResponseStatusModel();

        Map<String, Object> eftReturnMap = new HashMap<>();
        eftReturnMap.put("depositTransactionId", eftReturn.getOriginalDepositTransactionId());
        eftReturnMap.put("ecpReturnDate", LocalDate.ofInstant(eftReturn.getReturnTimestamp(), ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        eftReturnMap.put("amount", eftReturn.getReturnAmount());
        eftReturnMap.put("returnAmountDue", eftReturn.getReturnAmount());
        eftReturnMap.put("feeAmountDue", eftReturn.getReturnFee());
        eftReturnMap.put("returnReason", eftReturn.getReturnReasonCode());
        eftReturnMap.put("returnSource", ReturnSourceResource.PARSER);
        eftReturnMap.put("parserId", "MANUAL");
        eftReturnMap.put("sequenceNumber", "MANUAL");
        eftReturnMap.put("originalTransactionDate",(ZonedDateTime.parse(eftReturn.getOriginalTransactionDate())).toLocalDate().format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));

        ReturnFileUploadResource returnFileUploadResource = new ReturnFileUploadResource();
        returnFileUploadResource.setFilename(date + "-ui-uploaded-" + timestamp + ".csv");
        returnFileUploadResource.setUser(this.authHandler.getCurrentUser());
        returnFileUploadResource.setFileHeaders(properties.getEftReturnFileHeaders());
        returnFileUploadResource.setReturns(Collections.singletonList(eftReturnMap));
        returnFileUploadResource.setReturnSource(ReturnSourceResource.PARSER);

        try {
            status.success = creditServicesOps.uploadReturnFile(returnFileUploadResource);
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

    @GetMapping("/files")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<ReturnFileUploadRecordModel>> getReturnFiles(
    ) {
        APIResponseContainerModel<List<ReturnFileUploadRecordModel>> returnUploadRecords = this.creditServicesOps.getReturnUploadHistory();
        return returnUploadRecords;
    }

    @GetMapping("/files/{returnFileId}/unprocessed")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> getUnprocessedReturnRecordsFile(
            @PathVariable String returnFileId
    ) {
        UnprocessedRecordsFileModel UnprocessedRecordsFileModel = creditServicesOps.getUnprocessedReturnRecordsFile(returnFileId);
        String modelFilename = UnprocessedRecordsFileModel.getFilename();
        String modelFilenameNoColon = modelFilename.replace(":", "");
        String filename = FilenameUtils.removeExtension(modelFilenameNoColon) + "-unprocessed.csv";
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/csv");
        responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);

        StringBuilder csv = new StringBuilder();
        for (String row : UnprocessedRecordsFileModel.getData()) {
            csv.append(row).append("\r\n");
        }

        return new ResponseEntity<>(csv.toString(), responseHeaders, HttpStatus.OK);
    }

    @GetMapping("/files/{returnFileId}/errors")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<UploadParseError> getReturnParseErrors(@PathVariable String returnFileId){
        setPropagationData();

        List<UploadParseError> returnParseErrors = creditServicesOps.getReturnParseErrors(returnFileId);

        return returnParseErrors;
    }

    @GetMapping("/export/generate")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public String exportReturnsGenerate(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "sps_trans_id", required = false) String spsTransId,

            @RequestParam(value = "date_range_created_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeToCreated,
            @RequestParam(value = "date_range_created_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFromCreated,

            @RequestParam(value = "amount", required = false) @Min(0) BigDecimal amount,
            @RequestParam(value = "amount_to", required = false) @Min(0) BigDecimal amountRangeTo,
            @RequestParam(value = "amount_comparison", required = false) String amountComparisonOperator,
            @RequestParam(value = "last4", required = false) String last4,
            @RequestParam(value = "payment_method_type", required = false) String paymentMethodType,
            @RequestParam(value = "status", required = false) List<ReturnStatus> status,

            @RequestParam(value = "reason", required = false) String reason,

            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection
    ) {
        // get search params
        ReturnSearchParamsModel searchParams = new ReturnSearchParamsModel(
                isEmpty(spectrumCoreDivisionId) ? divisionUtility.getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization())
                        : divisionUtility.getDivisionQueryDetailsForDivision(authHandler.getCurrentUser().getSelectedOrganization(), spectrumCoreDivisionId),                isEmpty(billingAccountNumber) ? null : billingAccountNumber,
                isEmpty(spsTransId) ? null : spsTransId,
                dateRangeToCreated,
                dateRangeFromCreated,
                isEmpty(amount) ? null : amount,
                isEmpty(amountRangeTo) ? null : amountRangeTo,
                AmountComparator.fromResource(amountComparisonOperator),
                isEmpty(last4) ? null : last4,
                PaymentMethodType.fromResource(paymentMethodType),
                isEmpty(status) ? new ArrayList<>() : status,
                isEmpty(reason) ? null : reason,
                isEmpty(sortBy) ? null : sortBy,
                isEmpty(sortDirection) ? null : sortDirection
        );

        return this.reportGenerator.getReturnSearchResultsReport().startReportGeneration(searchParams);
    }

    @GetMapping("/export")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> exportReturns(@RequestParam String searchIdentifier) {
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/csv");
        responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cs-ui-returns-export.csv");

        try {
            String searchResults = this.reportGenerator.getReturnSearchResultsReport().getReport(searchIdentifier);
            return new ResponseEntity<>(searchResults, responseHeaders, HttpStatus.OK);
        } catch (ValidationException ex) {
            return new ResponseEntity<>("Unable to retrieve report. " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/export/status")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ReportGenerationStatus exportReturnsStatus(@RequestParam String searchIdentifier) {
        return this.reportGenerator.getReturnSearchResultsReport().checkReportStatus(searchIdentifier);
    }

    @PostMapping("/{returnId}/fee/reverse")
    @Permission(permission = PermissionList.CREDIT_SERVICES_RETURNS_REVERSE_FEE)
    public ReturnFeeReversalModel submitReturnFeeReversal(
            @PathVariable String returnId,
            @RequestBody ReturnFeeReversalModel reversal
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.submitReturnFeeReversalRequest(reversal, returnId);
    }

    @GetMapping("/archived/{transactionId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ElectronicFundsTransferReturnModel getArchivedReturn(
            @PathVariable String transactionId
    ) {
        setPropagationData(); // FIXME

        return this.creditServicesOps.getArchivedReturn(transactionId);
    }

    @GetMapping("/fee/{transactionId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public int getReturnFeeAmount(
            @PathVariable String transactionId
    ) {
        setPropagationData(); // FIXME

        return this.creditServicesOps.getReturnFeeAmount(transactionId);
    }

    private void ensureCurrentUserIsPrivileged() {
        if (authHandler.currentUserIsPrivileged()) return;
        throw new AccessDeniedException("Only supervisors can access this resource.");
    }

    private void ensureCurrentUserHasPartialRefundReversalPrivs() {
        User user = authHandler.getCurrentUser();
        if (Collections.disjoint(user.getRoles(), Arrays.asList(com.charter.payment.creditservices.ui.backend.bl.auth.sso.Role.SUPERVISOR, Role.ADMIN))) {
            throw new AccessDeniedException("Current user does not have the privileges to access this resource.");
        }
    }

    private void setPropagationData() {
        RequestPropagationData.instance().setUserId(authHandler.getCurrentUserId()); // FIXME
        RequestPropagationData.instance().setClientId("CREDIT-SERVICES-UI");
        RequestPropagationData.instance().setCorrelationId(UUID.randomUUID().toString());
    }
}
