package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.client.annotation.FeatureToggle;
import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.AmountComparator;
import com.charter.payment.creditservices.ui.backend.api.model.constants.FeatureFlagConstants;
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
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Min;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
@RequestMapping("/api/transactions/v2")
public class CreditServicesUIBackendTransactionsViewController {
    private final DivisionUtility divisionUtility;
    private final AuthenticationHandler authHandler;
    private final CreditServicesOps creditServicesViewOps;
    private final ReportGenerator reportGenerator;
    @Autowired
    public CreditServicesUIBackendTransactionsViewController(DivisionUtility divisionUtility, AuthenticationHandler authHandler, CreditServicesOps creditServicesViewOps, ReportGenerator reportGenerator) {
        this.divisionUtility = divisionUtility;
        this.authHandler = authHandler;
        this.creditServicesViewOps = creditServicesViewOps;
        this.reportGenerator = reportGenerator;
    }

    @GetMapping("")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    @FeatureToggle(FeatureFlagConstants.CHASE_ONLINE_FEATURE_CODE)
    public SearchReturnModel<ArchivedTransactionsListViewModel> getTransactions(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "provider_ref_trans_id", required = false) String providerRefTransid,
            @RequestParam(value = "sps_trans_id", required = false) String spsTransId,
            @RequestParam(value = "refund_trans_id", required = false) String refundTransId,
            @RequestParam(value = "status", required = false) List<String> status,
            @RequestParam(value = "date_range_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeTo,
            @RequestParam(value = "date_range_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFrom,
            @RequestParam(value = "transaction_type", required = false) String transactionType,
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
                paymentMethodType != null ? paymentMethodType.stream().map(PaymentMethodType::fromResource).collect(Collectors.toList()) : null,
                TransactionType.fromResource(transactionType),
                isEmpty(status) ? null : status.stream().map(PaymentTransactionStatusResource::fromValue).collect(Collectors.toList()),
                false,
                isEmpty(sortBy) ? null : sortBy,
                isEmpty(sortDirection) ? null : sortDirection,
                divisionUtility.getDivisionQueryDetailsForOrganization
                        (authHandler.getCurrentUser().getSelectedOrganization())
        );
        return  creditServicesViewOps.retrieveArchivedTransactionsView(searchParams);
    }
    @GetMapping("/export/generate")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    @FeatureToggle(FeatureFlagConstants.CHASE_ONLINE_FEATURE_CODE)
    public String exportTransactionsGenerate(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "provider_ref_trans_id", required = false) String providerRefTransid,
            @RequestParam(value = "sps_trans_id", required = false) String spsTransId,
            @RequestParam(value = "refund_trans_id", required = false) String refundTransId,
            @RequestParam(value = "status", required = false) List<String> status,
            @RequestParam(value = "date_range_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeTo,
            @RequestParam(value = "date_range_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFrom,
            @RequestParam(value = "transaction_type", required = false) String transactionType,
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
                paymentMethodType != null ? paymentMethodType.stream().map(PaymentMethodType::fromResource).collect(Collectors.toList()) : null,
                TransactionType.fromResource(transactionType),
                isEmpty(status) ? null : status.stream().map(PaymentTransactionStatusResource::fromValue).collect(Collectors.toList()),
                false,
                isEmpty(sortBy) ? null : sortBy,
                isEmpty(sortDirection) ? null : sortDirection,
                divisionUtility.getDivisionQueryDetailsForOrganization
                        (authHandler.getCurrentUser().getSelectedOrganization())
        );
        return this.reportGenerator.getArchivedTransactionViewSearchResultsReport().startReportGeneration(searchParams);
    }

    @GetMapping("/{transactionId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    @FeatureToggle(FeatureFlagConstants.CHASE_ONLINE_FEATURE_CODE)
    public ArchivedTransactionModel getTransaction(
            HttpServletResponse response,
            @PathVariable String transactionId,
            @RequestParam(value = "status", required = false, defaultValue = "COMPLETE") String status,
            @RequestParam(value = "invert_status", required = false, defaultValue = "false") Boolean invertStatus
    ) {
        setPropagationData(); // FIXME
        DivisionUtility.DivisionQueryDetails divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForOrganization
                (authHandler.getCurrentUser().getSelectedOrganization());
        ArchivedTransactionModel transaction = creditServicesViewOps.retrieveArchivedTransactionView(transactionId, divisionQueryDetails, invertStatus, status);

        if (transaction != null) {
            return transaction;
        } else {
            response.setStatus(404);
            return null;
        }
    }
    @GetMapping("/related-payments")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<ArchivedTransactionsListViewModel>> getRelatedPayments(
            @RequestParam String spsTransId,
            @RequestParam (value = "failed-pending",required = false, defaultValue = "false") Boolean failedPending
    ) {
        setPropagationData(); // FIXME
        DivisionUtility.DivisionQueryDetails divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForOrganization
                (authHandler.getCurrentUser().getSelectedOrganization());
        return creditServicesViewOps.retrieveRelatedPaymentsView(spsTransId, failedPending, divisionQueryDetails);
    }
    @GetMapping("/export/status")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    @FeatureToggle(FeatureFlagConstants.CHASE_ONLINE_FEATURE_CODE)
    public ReportGenerationStatus exportTransactionsStatus(@RequestParam String searchIdentifier) {
        return this.reportGenerator.getArchivedTransactionViewSearchResultsReport().checkReportStatus(searchIdentifier);
    }
    private void setPropagationData() {
        RequestPropagationData.instance().setUserId(authHandler.getCurrentUserId()); // FIXME
        RequestPropagationData.instance().setClientId("CREDIT-SERVICES-UI");
        RequestPropagationData.instance().setCorrelationId(UUID.randomUUID().toString());
    }
    }
