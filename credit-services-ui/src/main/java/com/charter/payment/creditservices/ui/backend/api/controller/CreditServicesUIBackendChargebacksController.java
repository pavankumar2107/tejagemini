package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.api.model.validator.permission.Permission;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerationStatus;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerator;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesErrorCode;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.RestError;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.ChargebackSourceResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@RestController
@RequestMapping("/api/chargebacks")
public class CreditServicesUIBackendChargebacksController {

    private final CreditServicesOps creditServicesOps;
    private final AuthenticationHandler authHandler;
    private final ReportGenerator reportGenerator;
    private final int defaultPageSize;
    private final CreditServicesUIBackendProperties properties;
    private final DivisionUtility divisionUtility;

    @Data
    public static class RespondedUpdate {
        private boolean responded;
    }

    @Autowired
    public CreditServicesUIBackendChargebacksController(
            CreditServicesOps creditServicesOps,
            AuthenticationHandler authHandler,
            CreditServicesUIBackendProperties creditServicesUIBackendProperties,
            ReportGenerator reportGenerator,
            DivisionUtility divisionUtility) {
        this.creditServicesOps = creditServicesOps;
        this.authHandler = authHandler;
        this.defaultPageSize  = creditServicesUIBackendProperties.getPagination().getDefaultPageSize();
        this.properties  = creditServicesUIBackendProperties;
        this.reportGenerator = reportGenerator;
        this.divisionUtility = divisionUtility;
    }

    @GetMapping("")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<SearchReturnModel<ChargebackTransactionModel>> getChargebacks(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "sps_trans_id", required = false) String spsTransId,
            @RequestParam(value = "date_range_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeTo,
            @RequestParam(value = "date_range_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFrom,
            @RequestParam(value = "last4", required = false) String last4,
            @RequestParam(value = "first6", required = false) String first6,
            @RequestParam(value = "sequence_number", required = false) String sequenceNumber,
            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection,
            @RequestParam(value = "provider_ref_trans_id", required = false) String providerRefTransId,

            // service other pages:
            // get inquiries
            @RequestParam(value = "is_inquiry", required = false) boolean isInquiry,

            // get processing chargebacks
            @RequestParam(value = "status", required = false) ChargebackStatus chargebackStatus,

            // get (un)allocated chargebacks
            @RequestParam(value = "allocated", required = false) Boolean allocated,

            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME

        ChargebackSearchParamsModel searchParams = new ChargebackSearchParamsModel(
                isEmpty(spectrumCoreDivisionId) ? divisionUtility.getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization()) :
                        divisionUtility.getDivisionQueryDetailsForDivision(authHandler.getCurrentUser().getSelectedOrganization(), spectrumCoreDivisionId),
                isEmpty(billingAccountNumber) ? null : billingAccountNumber,
                isEmpty(spsTransId) ? null: spsTransId,
                dateRangeTo,
                dateRangeFrom,
                isEmpty(sequenceNumber) ? null : sequenceNumber,
                isEmpty(last4) ? null : last4,
                isEmpty(first6) ? null : first6,
                isEmpty(chargebackStatus) ? null : chargebackStatus,
                isInquiry,
                allocated,
                isEmpty(sortBy) ? null : sortBy,
                isEmpty(sortDirection) ? null : sortDirection,
                isEmpty(providerRefTransId) ? null: providerRefTransId
        );

        APIResponseContainerModel<SearchReturnModel<ChargebackTransactionModel>> response = creditServicesOps.retrieveChargebacks(searchParams, 1, null);
        return response;
    }

    @PostMapping("")
    @Permission(permission = PermissionList.CREDIT_SERVICES_CHARGEBACK_CREATE)
    public APIResponseStatusModel createChargeback(
            @RequestParam(value = "source", required = true) ChargebackSource source,
            @RequestParam(value = "authTransactionId", required = true) String authTransactionId, // TODO: this an AUTH not a DEPOSIT transaction
            @RequestParam(value = "cardToken", required = true) String cardToken,
            @RequestParam(value = "cardType", required = true) CCType cardType,
            @RequestParam(value = "vendorReasonCode", required = true) String vendorReasonCode,
            @RequestParam(value = "chargebackDate", required = true) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate chargebackDate,
            @RequestParam(value = "chargebackAmount", required = true) BigDecimal chargebackAmount,
            @RequestParam(value = "responseDueDate", required = true) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate responseDueDate,
            @RequestParam(value = "sequenceNumber", required = true) String sequenceNumber,
            @RequestParam(value = "isInquiry", required = true) boolean isInquiry,

            @RequestParam(value = "a_disputeType", required = false) String a_disputeType,
            @RequestParam(value = "a_reasonText", required = false) String a_reasonText,
            @RequestParam(value = "a_division", required = false) String a_division,
            @RequestParam(value = "a_cardmemberName", required = false) String a_cardmemberName,
            @RequestParam(value = "a_adjustmentDate", required = false) String a_adjustmentDate,
            @RequestParam(value = "a_caseType", required = false) String a_caseType,
            @RequestParam(value = "a_settlementDate", required = false) String a_settlementDate,

            @RequestParam(value = "c_bundle", required = false) String c_bundle,
            @RequestParam(value = "c_ticketNumber", required = false) String c_ticketNumber,
            @RequestParam(value = "c_tokenMethod", required = false) String c_tokenMethod,
            @RequestParam(value = "c_authorizationDate", required = false) String c_authorizationDate,
            @RequestParam(value = "c_category", required = false) String c_category,
            @RequestParam(value = "c_statusFlag", required = false) String c_statusFlag,

            @RequestParam(value = "d_recordType", required = false) String d_recordType,
            @RequestParam(value = "d_caseStatus", required = false) String d_caseStatus,
            @RequestParam(value = "d_store", required = false) String d_store,
            @RequestParam(value = "d_merchantName", required = false) String d_merchantName,

            @RequestParam(value = "TDNumber", required = true) String TDNumber,
            @RequestParam(value = "agentName", required = true) String agentName
    ) {
        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();

        CreditCardChargebackModel chargeback = new CreditCardChargebackModel();

        //For OTP transactions
        TransactionModel transaction = this.creditServicesOps.retrieveTransactionByAuthId(authTransactionId);
        if(ObjectUtils.isEmpty(transaction))
        {
            //For recurring transactions
            transaction = this.creditServicesOps.retrieveTransaction(authTransactionId);
        }

        // TODO: validate this transaction somehow?
        if (ObjectUtils.isEmpty(transaction)) {
            status.success = false;
            status.errorCode = null; // TODO
            status.errorMessage = "Unable to retrieve associated CPS transaction.";
            return status;
        }

        String format = "MM/dd/yyyy";
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format);
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(format);

        List<Map<String, Object>> parsed_csv = new ArrayList<>();

        Map<String, Object> map = new HashMap<>();

        ChargebackSourceResource sourceResource = Arrays.stream(ChargebackSourceResource.values()).filter(
            e -> e.name().equalsIgnoreCase(source.toString())
        ).findAny().orElse(null);

        String formattedReasonCode = cardType.toString().charAt(0) + "_" + vendorReasonCode.split("_")[1].replace(".", "_");

        ChargebackVendorReasonCode reasonCode = Arrays.stream(ChargebackVendorReasonCode.values()).filter(
            e -> e.name().equalsIgnoreCase(formattedReasonCode)
        ).findAny().orElse(null);

        map.put("source", sourceResource);
        map.put("depositTransactionId", authTransactionId);
        map.put("cardToken", cardToken);
        map.put("cardType", CCType.toResource(cardType).getValue());
        map.put("reasonCode", reasonCode != null ? reasonCode.getCpsReasonCode() : "OTHER");
        map.put("vendorReasonCode", reasonCode != null ? reasonCode.getReasonCode() : vendorReasonCode);
        map.put("chargebackDate", chargebackDate.format(dateTimeFormatter));
        map.put("chargebackAmount", chargebackAmount);
        map.put("responseDueDate", responseDueDate.format(dateTimeFormatter));
        map.put("originalTransDate", simpleDateFormat.format(Date.from(transaction.getPaymentTransaction().getTimestamp())));
        map.put("originalTransAmount", transaction.getPaymentTransaction().getAmount());
        map.put("sequenceNumber", sequenceNumber);
        map.put("isInquiry", isInquiry ? "Y" : "N");
        map.put("TDNumber", TDNumber);
        map.put("agentName", agentName);

        Map<String, String> providerAttributes = new HashMap<>();

        if (source == ChargebackSource.AMEX) {
            providerAttributes.put("a_disputeType", a_disputeType);
            providerAttributes.put("a_reasonText", a_reasonText);
            providerAttributes.put("a_division", a_division);
            providerAttributes.put("a_cardmemberName", a_cardmemberName);
            providerAttributes.put("a_adjustmentDate", a_adjustmentDate);
            providerAttributes.put("a_caseType", a_caseType);
            providerAttributes.put("a_settlementDate", a_settlementDate);
        } else if (source == ChargebackSource.CHASE) {
            providerAttributes.put("c_bundle", c_bundle);
            providerAttributes.put("c_ticketNumber", c_ticketNumber);
            providerAttributes.put("c_tokenMethod", c_tokenMethod);
            providerAttributes.put("c_authorizationDate", c_authorizationDate);
            providerAttributes.put("c_category", c_category);
            providerAttributes.put("c_statusFlag", c_statusFlag);
        } else if (source == ChargebackSource.DISCOVER) {
            providerAttributes.put("d_recordType", d_recordType);
            providerAttributes.put("d_caseStatus", d_caseStatus);
            providerAttributes.put("d_store", d_store);
            providerAttributes.put("d_merchantName", d_merchantName);
        }

        providerAttributes.entrySet().removeIf(pair -> ObjectUtils.isEmpty(pair.getValue()));

        map.entrySet().removeIf(pair -> ObjectUtils.isEmpty(pair.getValue()));
        map.put("providerAttributes", providerAttributes);

        map.put("originalLine", null); // manual upload, there is no original line

        parsed_csv.add(map);

        Date now = new Date();
        String date = new SimpleDateFormat("MM-dd-yyyy").format(now);
        long timestamp = now.getTime();

        NewChargebackFileModel chargebackFile = new NewChargebackFileModel();
        chargebackFile.setUploadedBy(this.authHandler.getCurrentUser());
        chargebackFile.setFilename(date + "-ui-uploaded-" + timestamp + ".csv");

        StringBuilder fileHeaders = new StringBuilder();

        fileHeaders.append(
                "source," +
                "depositTransactionId," +
                "cardToken," +
                "cardType," +
                "reasonCode," +
                "vendorReasonCode," +
                "chargebackDate," +
                "chargebackAmount," +
                "responseDueDate," +
                "originalTransDate," +
                "originalTransAmount," +
                "sequenceNumber," +
                "merchantCategoryCode," +
                "isInquiry," +
                "TDNumber," +
                "agentName,"
        );

        if (source == ChargebackSource.AMEX) {
            fileHeaders.append(
                "a_disputeType," +
                "a_reasonText," +
                "a_inquiryInitials" +
                "a_division," +
                "a_cardmemberName," +
                "a_adjustmentDate," +
                "a_caseType," +
                "a_settlementDate"
            );
        } else if (source == ChargebackSource.CHASE) {
            fileHeaders.append(
                "c_bundle," +
                "c_ticketNumber," +
                "c_tokenMethod," +
                "c_authorizationDate," +
                "c_category," +
                "c_statusFlag"
            );
        } else if (source == ChargebackSource.DISCOVER) {
            fileHeaders.append(
                "d_recordType," +
                "d_caseStatus," +
                "d_store," +
                "d_merchantName"
            );
        }

        chargebackFile.setFileHeaders(fileHeaders.toString()); // manual upload, there are no file headers
        chargebackFile.setChargebacks(parsed_csv);

        this.creditServicesOps.uploadChargebackFile(chargebackFile);

        status.success = true;
        return status;
    }

    @GetMapping("/export/generate")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public String exportChargebacksGenerate(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "sps_trans_id", required = false) String spsTransId,
            @RequestParam(value = "date_range_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeTo,
            @RequestParam(value = "date_range_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFrom,
            @RequestParam(value = "last4", required = false) String last4,
            @RequestParam(value = "first6", required = false) String first6,
            @RequestParam(value = "sequence_number", required = false) String sequenceNumber,
            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection,
            @RequestParam(value = "provider_ref_trans_id", required = false) String providerRefTransId,

            // service other pages:
            // get inquiries
            @RequestParam(value = "is_inquiry", required = false) boolean isInquiry,

            // get processing chargebacks
            @RequestParam(value = "status", required = false) ChargebackStatus chargebackStatus,

            // get (un)allocated chargebacks
            @RequestParam(value = "allocated", required = false) Boolean allocated
    ) {
        setPropagationData(); // FIXME

        ChargebackSearchParamsModel searchParams = new ChargebackSearchParamsModel(
                isEmpty(spectrumCoreDivisionId) ? divisionUtility.getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization()) :
                        divisionUtility.getDivisionQueryDetailsForDivision(authHandler.getCurrentUser().getSelectedOrganization(), spectrumCoreDivisionId),
                isEmpty(billingAccountNumber) ? null : billingAccountNumber,
                isEmpty(spsTransId) ? null: spsTransId,
                dateRangeTo,
                dateRangeFrom,
                isEmpty(sequenceNumber) ? null : sequenceNumber,
                isEmpty(last4) ? null : last4,
                isEmpty(first6) ? null : first6,
                isEmpty(chargebackStatus) ? null : chargebackStatus,
                isInquiry,
                allocated,
                isEmpty(sortBy) ? null : sortBy,
                isEmpty(sortDirection) ? null : sortDirection,
                isEmpty(providerRefTransId) ? null: providerRefTransId
        );

        return this.reportGenerator.getChargebackSearchResultsReport().startReportGeneration(searchParams);
    }

    @GetMapping("/export")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> exportChargebacks(@RequestParam String searchIdentifier) {
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/csv");
        responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cs-ui-chargebacks-export.csv");

        try {
            String searchResults = this.reportGenerator.getChargebackSearchResultsReport().getReport(searchIdentifier);
            return new ResponseEntity<>(searchResults, responseHeaders, HttpStatus.OK);
        } catch (ValidationException ex) {
            return new ResponseEntity<>("Unable to retrieve report. " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/export/status")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ReportGenerationStatus exportChargebacksStatus(@RequestParam String searchIdentifier) {
        return this.reportGenerator.getChargebackSearchResultsReport().checkReportStatus(searchIdentifier);
    }

    @GetMapping("/unallocated/count")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public long getUnallocatedCount() {
        return this.creditServicesOps.getUnallocatedChargebacksCount(divisionUtility.getDivisionQueryDetailsForOrganization(authHandler.getCurrentUser().getSelectedOrganization()));
    }

    @GetMapping("/files")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<CreditCardChargebackFileUploadRecordModel>> getChargebackFiles(
            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME

        APIResponseContainerModel<List<CreditCardChargebackFileUploadRecordModel>> response = this.creditServicesOps.getChargebackUploadHistory(page, this.defaultPageSize);
        List<CreditCardChargebackFileUploadRecordModel> chargebackUploadRecords = response.getBody();
        List<CreditCardChargebackFileUploadRecordModel> validRecords = chargebackUploadRecords.stream()
                .filter(record -> !record.getFilename().contains(":"))
                .toList();

        for (CreditCardChargebackFileUploadRecordModel chargebackUploadRecord : validRecords) {
            String filename = FilenameUtils.removeExtension(chargebackUploadRecord.getFilename());
            chargebackUploadRecord.setProcessedReportAvailable(this.reportGenerator.getChargebacksProcessedReport().checkChargebackProcessedReportExists(filename));
        }

        return response;
    }

    @GetMapping("/files/{chargebackFileId}/errors")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<UploadParseError> getChargebackParseErrors(@PathVariable String chargebackFileId) {
        setPropagationData(); // FIXME

        List<UploadParseError> chargebackParseErrors = creditServicesOps.getChargebackParseErrors(chargebackFileId);

        return chargebackParseErrors;
    }

    @GetMapping("/files/{chargebackFileId}/unprocessed")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> getUnprocessedChargebackRecordsFile(
            @PathVariable String chargebackFileId
    ) {
        setPropagationData(); // FIXME

        UnprocessedRecordsFileModel unprocessedChargebackRecordsFile = creditServicesOps.getUnprocessedChargebackRecordsFile(chargebackFileId);

        String filename = FilenameUtils.removeExtension(unprocessedChargebackRecordsFile.getFilename()) + "-unprocessed.csv";

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/csv");
        responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);

        StringBuilder csv = new StringBuilder();
        for (String row : unprocessedChargebackRecordsFile.getData()) {
            csv.append(row).append("\r\n");
        }

        return new ResponseEntity<>(csv.toString(), responseHeaders, HttpStatus.OK);
    }

    @GetMapping("/files/processed")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> getProcessedChargebackRecordsFile(
            @RequestParam String chargebackFilename
    ) {
        setPropagationData(); // FIXME

        String filename = FilenameUtils.removeExtension(chargebackFilename);
        String outputFilename = FilenameUtils.removeExtension(chargebackFilename) + "-processed.csv";

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/csv");
        responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + outputFilename);

        try {
            String processedRecords = this.reportGenerator.getChargebacksProcessedReport().getChargebackProcessedReport(filename);
            return new ResponseEntity<>(processedRecords, responseHeaders, HttpStatus.OK);
        } catch (ValidationException ex) {
            return new ResponseEntity<>("Unable to retrieve report. " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/files/processed/generate")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public Boolean generateProcessedChargebackReportFile(
            @RequestParam String chargebackFileId,
            @RequestParam String chargebackFilename
    ) {
        setPropagationData(); // FIXME

        String filename = FilenameUtils.removeExtension(chargebackFilename);

        return this.reportGenerator.getChargebacksProcessedReport().startChargebackProcessedReportGeneration(chargebackFileId, filename);
    }

    @GetMapping("/files/processed/generate/status")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ReportGenerationStatus generateProcessedChargebackReportFileStatus(
            @RequestParam String chargebackFileId,
            @RequestParam String chargebackFilename
    ) {
        setPropagationData(); // FIXME

        String filename = FilenameUtils.removeExtension(chargebackFilename);

        return this.reportGenerator.getChargebacksProcessedReport().checkChargebackProcessedReportStatus(filename);
    }

    @DeleteMapping("/{chargebackId}/responded")
    @Permission(permission = PermissionList.CREDIT_SERVICES_CHARGEBACK_HANDLE_INQUIRY)
    public APIResponseStatusModel setInquiryResponded(@PathVariable String chargebackId, @RequestBody RespondedUpdate responded) {
        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();
        if (responded.isResponded()) {
            status.success = this.creditServicesOps.respondedToInquiry(chargebackId);
        } else {
            status.success = false;
            status.errorCode = APIResponseErrorCode.CHARGEBACK_INQUIRY_RESPONDED_FALSE;
            status.errorMessage = "Inquiry not responded to.";
        }
        return status;
    }

    @PatchMapping("/{chargebackId}/representment")
    @Permission(permission = PermissionList.CREDIT_SERVICES_CHARGEBACK_SET_REPRESENTMENT_STATUS)
    public APIResponseStatusModel updateRepresentmentStatus(@PathVariable String chargebackId, @RequestParam ChargebackRepresentmentStatus representmentStatus) {
        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();

        CreditCardChargebackModel chargeback = this.creditServicesOps.getChargeback(chargebackId);
        chargeback.getEvents().sort(new ChargebackEventComparator());
        CreditCardChargebackEventModel mostRecentEvent = Optional.ofNullable(chargeback.getEvents()).map(events -> events.get(events.size() - 1)).orElse(null);

        boolean isWithinTimeLimit = false;

        if (mostRecentEvent != null) {
            Instant now = Instant.now();
            Instant mostRecentTimestamp = mostRecentEvent.getChargebackEventTimestamp();
            long secondsElapsed = now.getEpochSecond() - mostRecentTimestamp.getEpochSecond();
            if (secondsElapsed < properties.getChargebackAllowSubsequentStatusChangeThresholdSeconds()) {
                isWithinTimeLimit = true;
            }
        }

        if (representmentStatus == ChargebackRepresentmentStatus.ACCEPTED || representmentStatus == ChargebackRepresentmentStatus.CHALLENGED) {
            // only allow this if the current representment status is UNHANDLED

            if (chargeback.getChargebackRepresentment() == ChargebackRepresentmentStatus.UNHANDLED  || isWithinTimeLimit) {
                chargeback.setChargebackRepresentment(representmentStatus);
                chargeback.setAllocations(null); // the update endpoint expects only one of status or allocations to be non-null
                status.success = this.creditServicesOps.updateChargeback(chargeback) != null;
            } else {
                status.success = false;
                status.errorCode = APIResponseErrorCode.CHARGEBACK_REPRESENTMENT_STATUS_REJECTED;
                status.errorMessage = "Chargeback cannot be edited unless it is UNHANDLED or within the change time limit.";
            }
        } else {
            status.success = false;
            status.errorCode = APIResponseErrorCode.CHARGEBACK_REPRESENTMENT_ALREADY_HANDLED;
            status.errorMessage = "Chargeback representment status passed is not manually settable.";
        }

        return status;
    }

    @PutMapping("/{chargebackId}/allocations")
    @Permission(permission = PermissionList.CREDIT_SERVICES_CHARGEBACK_HANDLE_MANUAL_ALLOCATION)
    public APIResponseStatusModel setChargebackAllocations(
            @PathVariable String chargebackId,
            @NotNull @RequestBody List<AllocationModel> allocations
    ) {
        setPropagationData(); // FIXME

        CreditCardChargebackModel chargeback = this.creditServicesOps.getChargeback(chargebackId);

        APIResponseStatusModel status = new APIResponseStatusModel();

        if (Boolean.TRUE.equals(chargeback.getManualAllocationRequired())) {
            this.creditServicesOps.updateChargebackAllocations(chargebackId, allocations);
            status.success = true;
        } else {
            status.success = false;
            status.errorCode = null; // TODO
            status.errorMessage = "Allocations cannot be updated when manual allocation is not required.";
        }

        return status;
    }

    @PostMapping("/ingest")
    @Permission(permission = PermissionList.CREDIT_SERVICES_CHARGEBACK_CREATE)
    public APIResponseStatusModel ingestChargebackActivityFile(
            @RequestHeader(value="filename") String filename,
            @RequestBody String csv
    ) {
        setPropagationData(); // FIXME

        log.info("Raw CSV ({}):\n{}", filename, csv);

        String[] lines = csv.split("\\r?\\n");
        String[] keys = lines[0].split(",");
        String fileHeaders = lines[0];

        List<Map<String, Object>> parsed_csv = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            // check if the line is blank
            if (lines[i].replaceAll("^[,]*$", "").trim().equals("")) {
                continue;
            }

            // remove quotation marks and commas from any numbers
            lines[i] = lines[i].replaceAll(",\"(\\d+),(\\d+.?\\d*)\"", ",$1$2");

            String[] vals = lines[i].split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)");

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

            parsed_csv.add(mapped_csv);
        }

        log.info("Parsed CSV ({}):\n{}", filename, ObjectFormatter.formatToJson(parsed_csv));

        NewChargebackFileModel chargebackFile = new NewChargebackFileModel();
        chargebackFile.setFilename(filename);
        chargebackFile.setUploadedBy(this.authHandler.getCurrentUser());
        chargebackFile.setFileHeaders(fileHeaders);
        chargebackFile.setChargebacks(parsed_csv);

        APIResponseStatusModel status = new APIResponseStatusModel();

        try {
            status.success = this.creditServicesOps.uploadChargebackFile(chargebackFile);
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

    @GetMapping("/archived/{transactionId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<CreditCardChargebackModel> getArchivedChargeback(
            @PathVariable String transactionId
    ) {
        setPropagationData(); // FIXME

        return this.creditServicesOps.getArchivedChargebacks(transactionId);
    }

    private void setPropagationData() {
        RequestPropagationData.instance().setUserId(authHandler.getCurrentUserId()); // FIXME
        RequestPropagationData.instance().setClientId("CREDIT-SERVICES-UI");
        RequestPropagationData.instance().setCorrelationId(UUID.randomUUID().toString());
    }
}

class ChargebackEventComparator implements Comparator<CreditCardChargebackEventModel> {
    @Override
    public int compare(CreditCardChargebackEventModel a, CreditCardChargebackEventModel b) {
        return a.getChargebackEventTimestamp().compareTo(b.getChargebackEventTimestamp());
    }
}