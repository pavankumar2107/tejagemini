package com.charter.payment.creditservices.ui.backend.api.controller;

import java.util.List;
import java.util.UUID;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.validator.permission.Permission;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.OrganizationDivisions;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.creditservices.ui.backend.api.controller.CreditServicesUIBackendRefundsController.ApprovalUpdate;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ApprovalStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.TaskStatus;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/misapplied-payments")
@Slf4j
public class CreditServicesUIBackendMisappliedPaymentController {

    private final AuthenticationHandler authHandler;
    private final CreditServicesOps creditServicesOps;
    private final int defaultPageSize;

    private final OrganizationDivisions organizationDivisions;

    @Autowired
    public CreditServicesUIBackendMisappliedPaymentController(
            CreditServicesOps creditServicesOps,
            AuthenticationHandler authHandler,
            CreditServicesUIBackendProperties creditServicesUIBackendProperties,
            OrganizationDivisions organizationDivisions
    ) {
        this.authHandler = authHandler;
        this.creditServicesOps = creditServicesOps;
        this.defaultPageSize  = creditServicesUIBackendProperties.getPagination().getDefaultPageSize();
        this.organizationDivisions = organizationDivisions;
    }

    @PostMapping("")
    @Permission(permission = PermissionList.CREDIT_SERVICES_MISAPPLIED_PAYMENTS_CREATE)
    public MisappliedPaymentRequestModel misappliedPaymentRequest(
        @Valid @RequestBody NewMisappliedPaymentRequestModel request)
    {
        setPropagationData(); // FIXME

        return creditServicesOps.submitNewMisappliedPaymentRequest(request);
    }

    @GetMapping("/tasks")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> getMyTasks(
            @RequestParam(defaultValue = "TODO") TaskStatus status,
            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection,

            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME
        APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> models = creditServicesOps.getMisappliedPaymentsAssociatedWithCurrentUser(status, page, defaultPageSize);
        return models;
    }

    @GetMapping("/approvals")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> getApprovals(
            @RequestParam(defaultValue = "PENDING") ApprovalStatus status,
            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection,

            @RequestParam(defaultValue = "1") int page
    ) {
        setPropagationData(); // FIXME
        String organizationName = authHandler.getCurrentUser().getSelectedOrganization();

        DivisionUtility divisionUtility = new DivisionUtility(this.organizationDivisions);
        DivisionUtility.DivisionQueryDetails divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForOrganization(organizationName);

        APIResponseContainerModel<List<MisappliedPaymentTransactionModel>> models = creditServicesOps.getMisappliedPaymentsWithPendingApprovals(status, page, defaultPageSize, divisionQueryDetails.divisions, divisionQueryDetails.invert);
        return models;
    }

    @PutMapping("/{misappliedPaymentRequestId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_MISAPPLIED_PAYMENTS_HANDLE_APPROVAL)
    public APIResponseStatusModel updateApproval(
            @PathVariable String misappliedPaymentRequestId,
            @NotNull @RequestBody ApprovalUpdate approvalUpdate
    ) {
        log.info("Updating approval: {}, Approved: {}, Notes: {}", misappliedPaymentRequestId, approvalUpdate.approved, approvalUpdate.notes);

        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();
        status.success = creditServicesOps.handleMisappliedPaymentApproval(misappliedPaymentRequestId, approvalUpdate.approved);
        return status;
    }

    @GetMapping("/archived/{transactionId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<MisappliedPaymentRequestModel> getArchivedMisappliedPayment(
            @PathVariable String transactionId
    ) {
        setPropagationData(); // FIXME

        //return this.creditServicesOps.getArchivedChargebacks(transactionId);
        return this.creditServicesOps.getArchivedMisappliedPayments(transactionId);
    }

    private void setPropagationData() {
        RequestPropagationData.instance().setUserId(authHandler.getCurrentUserId());
        RequestPropagationData.instance().setClientId("CREDIT_SERVICES_UI");
        RequestPropagationData.instance().setCorrelationId(UUID.randomUUID().toString());
    }
}