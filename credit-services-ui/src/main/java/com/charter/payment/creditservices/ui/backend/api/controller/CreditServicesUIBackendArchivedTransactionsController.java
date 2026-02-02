package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.AmountComparator;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.TransactionType;
import com.charter.payment.creditservices.ui.backend.api.model.validator.permission.Permission;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerationStatus;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerator;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.PaymentTransactionStatusResource;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/transactions/archived")
public class CreditServicesUIBackendArchivedTransactionsController {
    private CreditServicesOps creditServicesOps;
    private AuthenticationHandler authHandler;
    private final ReportGenerator reportGenerator;
    private int defaultPageSize;
    private final DivisionUtility divisionUtility;

    @Autowired
    public CreditServicesUIBackendArchivedTransactionsController(
            CreditServicesOps creditServicesOps,
            AuthenticationHandler authHandler,
            CreditServicesUIBackendProperties creditServicesUIBackendProperties,
            ReportGenerator reportGenerator,
            DivisionUtility divisionUtility
            ) {
        this.creditServicesOps = creditServicesOps;
        this.authHandler = authHandler;
        this.defaultPageSize  = creditServicesUIBackendProperties.getPagination().getDefaultPageSize();
        this.reportGenerator = reportGenerator;
        this.divisionUtility = divisionUtility;
    }

    @GetMapping("")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<SearchReturnModel<ArchivedTransactionModel>> getTransactions(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "provider_ref_trans_id", required = false) String providerRefTransid,
            @RequestParam(value = "sps_trans_id", required = false) String spsTransId,
            @RequestParam(value = "refund_trans_id", required = false) String refundTransId,

            @RequestParam(value = "date_range_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeTo,
            @RequestParam(value = "date_range_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFrom,
            
            @RequestParam(value = "amount", required = false) @Min(0) BigDecimal amount,
            @RequestParam(value = "amount_to", required = false) @Min(0) BigDecimal amountRangeTo,
            @RequestParam(value = "amount_comparison", required = false) String amountComparisonOperator,
            @RequestParam(value = "last4", required = false) String last4,
            @RequestParam(value = "cc_first6", required = false) String CCFirst6,
            @RequestParam(value = "payment_method_type", required = false) List<String> paymentMethodType,
            @RequestParam(value = "transaction_type", required = false) String transactionType,

            @RequestParam(value = "status", required = false) List<String> status,
            @RequestParam(value = "invert_status", required = false) Boolean invertStatus,

            @RequestParam(value = "sort_by", required = false) List<String> sortBy,
            @RequestParam(value = "sort_direction", required = false) List<String> sortDirection,

            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME

        // get search params
        TransactionSearchParamsModel searchParams = new TransactionSearchParamsModel(
                isEmpty(spectrumCoreDivisionId) ? null : spectrumCoreDivisionId,
                isEmpty(billingAccountNumber) ? null : billingAccountNumber,
                isEmpty(providerRefTransid) ? null : providerRefTransid,
                isEmpty(spsTransId) ? null : spsTransId,
                isEmpty(refundTransId) ? null : refundTransId,
                dateRangeTo,
                dateRangeFrom,
                isEmpty(amount) ? null : amount,
                isEmpty(amountRangeTo) ? null : amountRangeTo,
                AmountComparator.fromResource(amountComparisonOperator),
                isEmpty(last4) ? null : last4,
                isEmpty(CCFirst6) ? null : CCFirst6,
                paymentMethodType.stream().map(PaymentMethodType::fromResource).collect(Collectors.toList()),
                TransactionType.fromResource(transactionType),
                isEmpty(status) ? null : status.stream()
                        .map(PaymentTransactionStatusResource::fromValue)
                        .collect(Collectors.toList()),
                invertStatus,
                isEmpty(sortBy) ? null : sortBy,
                isEmpty(sortDirection) ? null : sortDirection,
                divisionUtility.getDivisionQueryDetailsForOrganization
                        (authHandler.getCurrentUser().getSelectedOrganization())
        );

        // TODO: remove this debug statement
        //log.info("Getting Transactions");

        APIResponseContainerModel<SearchReturnModel<ArchivedTransactionModel>> response = creditServicesOps.retrieveArchivedTransactions(searchParams, page, null);
        return response;
    }

    @GetMapping("/export/generate")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public String exportTransactionsGenerate(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "provider_ref_trans_id", required = false) String providerRefTransid,
            @RequestParam(value = "sps_trans_id", required = false) String spsTransId,
            @RequestParam(value = "refund_trans_id", required = false) String refundTransId,

            @RequestParam(value = "date_range_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeTo,
            @RequestParam(value = "date_range_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFrom,

            @RequestParam(value = "amount", required = false) @Min(0) BigDecimal amount,
            @RequestParam(value = "amount_to", required = false) @Min(0) BigDecimal amountRangeTo,
            @RequestParam(value = "amount_comparison", required = false) String amountComparisonOperator,
            @RequestParam(value = "last4", required = false) String last4,
            @RequestParam(value = "cc_first6", required = false) String CCFirst6,
            @RequestParam(value = "payment_method_type", required = false) List<String> paymentMethodType,
            @RequestParam(value = "transaction_type", required = false) String transactionType,

            @RequestParam(value = "status", required = false) List<String> status,
            @RequestParam(value = "invert_status", required = false) Boolean invertStatus,

            @RequestParam(value = "sort_by", required = false) List<String> sortBy,
            @RequestParam(value = "sort_direction", required = false) List<String> sortDirection,

            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME

        TransactionSearchParamsModel searchParams = new TransactionSearchParamsModel(
                isEmpty(spectrumCoreDivisionId) ? null : spectrumCoreDivisionId,
                isEmpty(billingAccountNumber) ? null : billingAccountNumber,
                isEmpty(providerRefTransid) ? null : providerRefTransid,
                isEmpty(spsTransId) ? null : spsTransId,
                isEmpty(refundTransId) ? null : refundTransId,
                dateRangeTo,
                dateRangeFrom,
                isEmpty(amount) ? null : amount,
                isEmpty(amountRangeTo) ? null : amountRangeTo,
                AmountComparator.fromResource(amountComparisonOperator),
                isEmpty(last4) ? null : last4,
                isEmpty(CCFirst6) ? null : CCFirst6,
                paymentMethodType.stream().map(PaymentMethodType::fromResource).collect(Collectors.toList()),
                TransactionType.fromResource(transactionType),
                isEmpty(status) ? null : status.stream().map(PaymentTransactionStatusResource::fromValue).collect(Collectors.toList()),
                invertStatus,
                isEmpty(sortBy) ? null : sortBy,
                isEmpty(sortDirection) ? null : sortDirection,
                divisionUtility.getDivisionQueryDetailsForOrganization
                        (authHandler.getCurrentUser().getSelectedOrganization())
        );

        return this.reportGenerator.getArchivedTransactionSearchResultsReport().startReportGeneration(searchParams);
    }

    @GetMapping("/export/status")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ReportGenerationStatus exportTransactionsStatus(@RequestParam String searchIdentifier) {
        return this.reportGenerator.getArchivedTransactionSearchResultsReport().checkReportStatus(searchIdentifier);
    }

    private void setPropagationData() {
        RequestPropagationData.instance().setUserId(authHandler.getCurrentUserId()); // FIXME
        RequestPropagationData.instance().setClientId("CREDIT-SERVICES-UI");
        RequestPropagationData.instance().setCorrelationId(UUID.randomUUID().toString());
    }
    @GetMapping("/export")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> exportTransations(@RequestParam String searchIdentifier) {
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/csv");
        responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cs-ui-archived-transactions-export.csv");

        try {
            String searchResults = this.reportGenerator.getTransactionSearchResultsReport().getReport(searchIdentifier);
            return new ResponseEntity<>(searchResults, responseHeaders, HttpStatus.OK);
        } catch (ValidationException ex) {
            return new ResponseEntity<>("Unable to retrieve report. " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/related-payments")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<ArchivedTransactionModel>> getRelatedPayments(
            @RequestParam String spsTransId,
            @RequestParam (value = "failed-pending") String failedPending
    ) {
        setPropagationData(); // FIXME
        return creditServicesOps.retrieveRelatedArchivedPayments(spsTransId, failedPending.equals("true"));
    }
}
