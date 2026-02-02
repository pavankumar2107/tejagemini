package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.api.model.validator.permission.Permission;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerator;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.OrganizationDivisions;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.*;

import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@RestController
@RequestMapping("/api/restrictions")
public class CreditServicesUIBackendRestrictionsController {

    private final CreditServicesOps creditServicesOps;
    private final AuthenticationHandler authHandler;
    private final OrganizationDivisions organizationDivisions;

    @Autowired
    public CreditServicesUIBackendRestrictionsController(
            CreditServicesOps creditServicesOps,
            AuthenticationHandler authHandler,
            OrganizationDivisions organizationDivisions
    ) {
        this.creditServicesOps = creditServicesOps;
        this.authHandler = authHandler;
        this.organizationDivisions = organizationDivisions;
    }

    @GetMapping("")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<SearchReturnModel<RestrictionModel>> getRestrictions(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "date_range_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeTo,
            @RequestParam(value = "date_range_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFrom,
            @RequestParam(value = "reason", required = false) RestrictionReason reason,
            @RequestParam(value = "type", required = false) PaymentMethodType type,

            @RequestParam(value = "sort_by", required = false) String sortBy,
            @RequestParam(value = "sort_direction", required = false) String sortDirection
    ) {
        setPropagationData(); // FIXME

        String organizationName = authHandler.getCurrentUser().getSelectedOrganization();
        DivisionUtility divisionUtility = new DivisionUtility(this.organizationDivisions);
        DivisionUtility.DivisionQueryDetails divisionQueryDetails;
        if(isEmpty(spectrumCoreDivisionId)){
            divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForOrganization(organizationName);
        }
        else {
            divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForDivision(organizationName, spectrumCoreDivisionId);
        }


        RestrictionSearchParamsModel searchParams = new RestrictionSearchParamsModel(
                null, // ignore restrictionId for now
                null, //ignore spectrumCoreDivisionId, use divisions list instead
                isEmpty(billingAccountNumber) ? null : billingAccountNumber,
                null, // ignore active for now
                isEmpty(type) ? null : type,
                isEmpty(reason) ? null : Collections.singletonList(reason),
                dateRangeTo,
                dateRangeFrom,
                divisionQueryDetails.divisions,
                divisionQueryDetails.invert
        );

        APIResponseContainerModel<SearchReturnModel<RestrictionModel>> response = creditServicesOps.retrieveRestrictions(searchParams);
        return response;
    }

    @PostMapping("")
    @Permission(permission = PermissionList.CREDIT_SERVICES_RESTRICTIONS_CREATE)
    public APIResponseStatusModel createRestriction(
            @RequestBody @Valid RestrictionRequestModel restrictionRequest
    ) {
        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();

        try {
            creditServicesOps.createRestriction(restrictionRequest);
            status.success = true;
        } catch (Exception ex) {
            status.success = false;
            status.errorMessage = ex.getMessage();
        }

        return status;
    }

    @PutMapping("{restrictionId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_RESTRICTIONS_UPDATE)
    public RestrictionModel updateRestriction(
            @PathVariable String restrictionId,
            @RequestBody @Valid RestrictionRequestModel restrictionUpdate
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.updateRestriction(restrictionId, restrictionUpdate);
    }

    @PostMapping("/account")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseStatusModel checkAccountExists(
            @RequestBody CustomerIdentityModel customerIdentity
    ) {
        setPropagationData(); // FIXME

        APIResponseStatusModel status = new APIResponseStatusModel();

        try {
            boolean check = creditServicesOps.checkAccountExists(customerIdentity);
            status.success = check;
        } catch (Exception ex) {
            status.success = false;
            status.errorMessage = ex.getMessage();
        }

        return status;
    }

    @PostMapping("/accounts")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<AccountModel> searchAccounts(
            @RequestBody CustomerIdentityModel customerIdentity
    ) {
        setPropagationData(); // FIXME

        return creditServicesOps.retrieveAccountInformation(customerIdentity);
    }

    private void setPropagationData() {
        RequestPropagationData.instance().setUserId(authHandler.getCurrentUserId());
        RequestPropagationData.instance().setClientId("CREDIT-SERVICES-UI");
        RequestPropagationData.instance().setCorrelationId(UUID.randomUUID().toString());
    }
}
