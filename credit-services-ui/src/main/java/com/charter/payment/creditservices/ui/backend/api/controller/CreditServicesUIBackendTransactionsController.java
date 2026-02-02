package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.AmountComparator;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentExceptionsStatus;
import com.charter.payment.creditservices.ui.backend.api.model.validator.permission.Permission;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerationStatus;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerator;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import com.charter.payment.creditservices.ui.backend.config.OrganizationConfiguration;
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
@RequestMapping("/api/transactions")
public class CreditServicesUIBackendTransactionsController {
    private CreditServicesOps creditServicesOps;
    private AuthenticationHandler authHandler;
    private final ReportGenerator reportGenerator;
    private final OrganizationConfiguration organizationConfiguration;
    private final DivisionUtility divisionUtility;

    @Autowired
    public CreditServicesUIBackendTransactionsController(
            CreditServicesOps creditServicesOps,
            AuthenticationHandler authHandler,
            ReportGenerator reportGenerator,
            OrganizationConfiguration organizationConfiguration,
            DivisionUtility divisionUtility
            ) {
        this.creditServicesOps = creditServicesOps;
        this.authHandler = authHandler;
        this.reportGenerator = reportGenerator;
        this.organizationConfiguration = organizationConfiguration;
        this.divisionUtility = divisionUtility;
    }

    @GetMapping("")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<SearchReturnModel<TransactionModel>> getTransactions(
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

            @RequestParam(value = "sort_by", required = false) List<String> sortBy,
            @RequestParam(value = "sort_direction", required = false) List<String> sortDirection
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
                null,
                null,
                null,
                isEmpty(sortBy) ? null : sortBy,
                isEmpty(sortDirection) ? null : sortDirection,
                divisionUtility.getDivisionQueryDetailsForOrganization
                        (authHandler.getCurrentUser().getSelectedOrganization())
        );

        return creditServicesOps.retrieveTransactions(searchParams);
    }

    @GetMapping("/related-payments")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<TransactionModel>> getRelatedPayments(
            @RequestParam String spsTransId
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.retrieveRelatedPayments(spsTransId);
    }

    @GetMapping("/{transactionId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public TransactionModel getTransaction(
            HttpServletResponse response,
            @PathVariable String transactionId
    ) {
        setPropagationData(); // FIXME

        List<TransactionModel> transactions = creditServicesOps.retrieveTransactions(Arrays.asList(transactionId));

        if (transactions.size() > 0) {
            return transactions.get(0);
        } else {
            response.setStatus(404);
            return null;
        }
    }

    @GetMapping("/auth/{authId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public TransactionModel getTransactionByAuthId(
            @PathVariable String authId
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.retrieveTransactionByAuthId(authId);
    }

    @PutMapping("/{transactionId}/refunds/{refundRequestId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_REFUNDS_UPDATE)
    public APIResponseContainerModel<RefundModel> updateRefund(
            @PathVariable String transactionId,
            @PathVariable String refundRequestId,
            @RequestBody RefundModel refundRequest
    ) {
        setPropagationData(); // FIXME

        if (refundRequest.getRefundRequestId() == null) {
            refundRequest.setRefundRequestId(refundRequestId);
        }

        RefundModel updated_refund = creditServicesOps.updateRefundRequest(transactionId, refundRequest);

        APIResponseContainerModel<RefundModel> response = new APIResponseContainerModel<>();
        response.setBody(updated_refund);

        return response;
    }

    @PostMapping("/{transactionId}/refunds")
    @Permission(permission = PermissionList.CREDIT_SERVICES_REFUNDS_CREATE)
    public APIResponseContainerModel<RefundModel> submitRefund(
            @PathVariable String transactionId,
            @RequestBody RefundSubmissionModel refundRequest
    ) {
        setPropagationData(); // FIXME

        log.info("Received refund submission for: {}", transactionId);
        OrganizationConfiguration.OrgConfigs orgConfigs = organizationConfiguration.getOrganizationConfigurations(authHandler.getCurrentUser().getSelectedOrganization());
        if (orgConfigs.getRefundApprovalThreshold().compareTo(refundRequest.getAmount()) <= 0) {

            // set refund status to PENDING_APPROVAL
            log.info("RefundRequest of amount ${} is greater than approval threshold of ${}... Setting to PENDING_APPROVAL",
                    refundRequest.getAmount(), orgConfigs.getRefundApprovalThreshold());

            refundRequest.setStatus(PaymentExceptionsStatus.PENDING_APPROVAL);
        }

        RefundModel refund = creditServicesOps.submitRefundRequest(transactionId, refundRequest.getRefundRequestId(), refundRequest);

        APIResponseContainerModel<RefundModel> response = new APIResponseContainerModel<>();
        response.setBody(refund);

        return response;
    }

    @GetMapping("/depositsByRefund")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<TransactionModel> getTransactionsBasedOnDepositIdMulti(
            @RequestParam List<String> depositIds
    ) {
        setPropagationData(); // FIXME

        log.info("depositsByRefund: " + com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter.formatToJson(depositIds));

        List<TransactionModel> transactions = creditServicesOps.retrieveTransactions(depositIds);

        return transactions;
    }

    private void setPropagationData() {
        RequestPropagationData.instance().setUserId(authHandler.getCurrentUserId()); // FIXME
        RequestPropagationData.instance().setClientId("CREDIT-SERVICES-UI");
        RequestPropagationData.instance().setCorrelationId(UUID.randomUUID().toString());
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

            @RequestParam(value = "sort_by", required = false) List<String> sortBy,
            @RequestParam(value = "sort_direction", required = false) List<String> sortDirection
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
                null,
                null,
                null,
                isEmpty(sortBy) ? null : sortBy,
                isEmpty(sortDirection) ? null : sortDirection,
                divisionUtility.getDivisionQueryDetailsForOrganization
                        (authHandler.getCurrentUser().getSelectedOrganization())
        );

        return this.reportGenerator.getTransactionSearchResultsReport().startReportGeneration(searchParams);
    }

    @GetMapping("/export")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ResponseEntity<String> exportTransactions(@RequestParam String searchIdentifier) {
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.set(HttpHeaders.CONTENT_TYPE, "text/csv");
        responseHeaders.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cs-ui-transactions-export.csv");

        try {
            String searchResults = this.reportGenerator.getTransactionSearchResultsReport().getReport(searchIdentifier);
            return new ResponseEntity<>(searchResults, responseHeaders, HttpStatus.OK);
        } catch (ValidationException ex) {
            return new ResponseEntity<>("Unable to retrieve report. " + ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/export/status")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public ReportGenerationStatus exportTransactionsStatus(@RequestParam String searchIdentifier) {
        return this.reportGenerator.getTransactionSearchResultsReport().checkReportStatus(searchIdentifier);
    }
}
