package com.charter.payment.creditservices.ui.backend.api.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.*;

import com.charter.payment.common.RequestPropagationData;
import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.APIResponseContainerModel;
import com.charter.payment.creditservices.ui.backend.api.model.APIResponseStatusModel;
import com.charter.payment.creditservices.ui.backend.api.model.BlacklistFileModel;
import com.charter.payment.creditservices.ui.backend.api.model.UploadParseError;
import com.charter.payment.creditservices.ui.backend.api.model.constants.APIResponseErrorCode;
import com.charter.payment.creditservices.ui.backend.api.model.validator.permission.Permission;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.OrganizationDivisions;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import com.charter.payment.paymentmethods.blacklist.client.BlacklistedPaymentMethodServices;
import com.charter.payment.paymentmethods.blacklist.client.domain.BlacklistedCreditCardSearchParams;
import com.charter.payment.paymentmethods.blacklist.client.domain.BlacklistedEFTSearchParams;
import com.charter.payment.paymentmethods.blacklist.client.resource.*;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import static org.springframework.util.ObjectUtils.isEmpty;



@Slf4j
@RestController
@RequestMapping("/api/blacklist")
public class CreditServicesUIBackendBlacklistController {

    private final BlacklistedPaymentMethodServices blacklist;
    private final AuthenticationHandler authHandler;
    private final CreditServicesOps creditServicesOps;
    private final int defaultPageSize;
    private final OrganizationDivisions organizationDivisions;

    @Autowired
    public CreditServicesUIBackendBlacklistController(
            CreditServicesOps creditServicesOps,
            BlacklistedPaymentMethodServices blacklist,
            AuthenticationHandler authHandler,
            CreditServicesUIBackendProperties properties,
            OrganizationDivisions organizationDivisions
    ) {
        this.blacklist = blacklist;
        this.authHandler = authHandler;
        this.creditServicesOps = creditServicesOps;
        this.defaultPageSize = properties.getPagination().getDefaultPageSize();
        this.organizationDivisions = organizationDivisions;
    }

    @PostMapping("/")
    @Permission(permission = PermissionList.CREDIT_SERVICES_BLACKLIST_CREATE)
    public APIResponseStatusModel createBlacklistedPaymentMethodBySpsTransId(
        @RequestBody BlacklistedGenericPaymentMethodRequestResource request) 
    {
        setPropagationData(); // FIXME

        APIResponseStatusModel response = new APIResponseStatusModel();

        BulkCreationResultResource result;
        try {
            result = blacklist.createBlacklistedPaymentMethodsBySpsTransId(Collections.singletonList(request));
            if (result.getSuccessful().isEmpty()) {
                // if not succesful, get the note from the errored payment method
                response.success = false;

                Optional<FailedBlacklistCreationAttemptResource> failureResource = result.getFailed().stream().findFirst();
                failureResource.ifPresent(failedBlacklistCreationAttemptResource ->
                        response.errorMessage = failedBlacklistCreationAttemptResource.getFailureReason()
                );
            } else {
                response.success = true;
            }
        } catch (Exception ex) {
            response.success = false;
            response.errorCode = APIResponseErrorCode.UNHANDLED_ERROR;
            response.errorMessage = ex.getMessage();
        }

        return response;
    }

    @PostMapping("/bulk")
    @Permission(permission = PermissionList.CREDIT_SERVICES_BLACKLIST_CREATE)
    public APIResponseStatusModel createBlacklistedPaymentMethodsBySpsTransId(
        @RequestPart String csv,
        @RequestPart String filename
    )
    {
        setPropagationData(); // FIXME
        return creditServicesOps.uploadBlacklistBulkFile(filename, csv);

    }

    @GetMapping("/files")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public APIResponseContainerModel<List<BlacklistFileModel>> getUploadHistory(@RequestParam(defaultValue = "1") Integer page)
    {
        setPropagationData(); // FIXME

        return creditServicesOps.getBlacklistFileUploadHistory(defaultPageSize, page);
    }

    @GetMapping("/files/{blacklistFileId}/errors")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public List<UploadParseError> getBlacklistParseErrors(@PathVariable String blacklistFileId) {
        setPropagationData();

        List<UploadParseError> blacklistParseErrors = creditServicesOps.getBlacklistParseErrors(blacklistFileId);

        return blacklistParseErrors;
    }

    @GetMapping("/credit-card")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public CustomPageResource<BlacklistedCreditCardResource> getBlacklistedCreditCards(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
            @RequestParam(value = "solo", required = false) String soloAccountNumber,
			@RequestParam(value = "sps_trans_id", required = false) String spsTransId,
			@RequestParam(value = "created_by", required = false) String createdBy,
			@RequestParam(value = "disabled_by", required = false) String disabledBy,
			@RequestParam(value = "token", required = false) String token,
            @RequestParam(value = "date_range_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeTo,
            @RequestParam(value = "date_range_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFrom,
            @RequestParam(value = "status", required = false) BlacklistStatusResource status,
            @RequestParam(value = "page_size", required = false) Integer pageSize,
            @RequestParam(value = "page_number", required = false) Integer pageNumber
    ) {
        setPropagationData(); // FIXME

        String organizationName = authHandler.getCurrentUser().getSelectedOrganization();
        DivisionUtility divisionUtility = new DivisionUtility(this.organizationDivisions);
        DivisionUtility.DivisionQueryDetails divisionQueryDetails;
        if(!isEmpty(spectrumCoreDivisionId)){
            divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForDivision(organizationName, spectrumCoreDivisionId);
        }
        else {
            divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForOrganization(organizationName);
        }

        BlacklistedCreditCardSearchParams searchParams = BlacklistedCreditCardSearchParams 
                .builder()
                .spectrumCoreDivisionId(spectrumCoreDivisionId)
                .billingAccountNumber(billingAccountNumber)
                .soloAccountNumber(soloAccountNumber != null && !soloAccountNumber.isEmpty() ? Long.valueOf(soloAccountNumber) : null)
                .spsTransId(spsTransId)
                .createdBy(createdBy)
                .disabledBy(disabledBy)
                .token(token)
                .blacklistStatus(status)
                .after(dateRangeFrom != null ? dateRangeFrom.atStartOfDay().toInstant(ZoneOffset.UTC) : null)
                .before(dateRangeTo != null ? dateRangeTo.atTime(LocalTime.MAX).toInstant(ZoneOffset.UTC) : null)
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .divisions(divisionQueryDetails.divisions)
                .invert(divisionQueryDetails.invert)
                .build();

        return blacklist.searchBlacklistedCreditCard(searchParams);
    }

    @PostMapping("credit-card")
    @Permission(permission = PermissionList.CREDIT_SERVICES_BLACKLIST_CREATE)
    public APIResponseStatusModel createBlacklistedCreditCard(@RequestBody BlacklistedCreditCardRequestResource blacklistRequest) {
        setPropagationData(); // FIXME

        APIResponseStatusModel response = new APIResponseStatusModel();

        try {
            blacklist.createBlacklistedCreditCard(blacklistRequest);
            response.success = true;
        } catch (Exception ex) {
            response.success = false;
            response.errorCode = APIResponseErrorCode.UNHANDLED_ERROR;
            response.errorMessage = ex.getMessage();
        }

        return response;
    }

    @DeleteMapping("/credit-card/{blacklistId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_BLACKLIST_DISABLE)
    public APIResponseStatusModel disableBlacklistedCreditCard(@PathVariable String blacklistId) {
        setPropagationData(); // FIXME

        APIResponseStatusModel response = new APIResponseStatusModel();

        try {
            blacklist.disableBlacklistedCreditCard(Long.valueOf(blacklistId));
            response.success = true;
        } catch (Exception ex) {
            response.success = false;
            response.errorCode = APIResponseErrorCode.UNHANDLED_ERROR;
            response.errorMessage = ex.getMessage();
        }

        return response;
    }

    @GetMapping("/eft")
    @Permission(permission = PermissionList.CREDIT_SERVICES_GLOBAL_READ)
    public CustomPageResource<BlacklistedEFTResource> getBlacklistedEFTs(
            @RequestParam(value = "div_id", required = false) String spectrumCoreDivisionId,
            @RequestParam(value = "ban", required = false) String billingAccountNumber,
			@RequestParam(value = "sps_trans_id", required = false) String spsTransId,
            @RequestParam(value = "solo", required = false) String soloAccountNumber,
			@RequestParam(value = "created_by", required = false) String createdBy,
			@RequestParam(value = "disabled_by", required = false) String disabledBy,
			@RequestParam(value = "account_number", required = false) String accountNumber,
			@RequestParam(value = "routing_number", required = false) String routingNumber,
            @RequestParam(value = "return_reason_code", required = false) ReturnReasonCodeResource returnReasonCode,
            @RequestParam(value = "date_range_to", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeTo,
            @RequestParam(value = "date_range_from", required = false) @DateTimeFormat(pattern = "yyyy-M-d") LocalDate dateRangeFrom,
            @RequestParam(value = "status", required = false) BlacklistStatusResource status,
            @RequestParam(value = "page_size", required = false) Integer pageSize,
            @RequestParam(value = "page_number", required = false) Integer pageNumber
    ) {
        setPropagationData(); // FIXME

        String organizationName = authHandler.getCurrentUser().getSelectedOrganization();
        DivisionUtility divisionUtility = new DivisionUtility(this.organizationDivisions);
        DivisionUtility.DivisionQueryDetails divisionQueryDetails;
        if(!isEmpty(spectrumCoreDivisionId)){
            divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForDivision(organizationName, spectrumCoreDivisionId);
        }
        else {
            divisionQueryDetails = divisionUtility.getDivisionQueryDetailsForOrganization(organizationName);
        }

        BlacklistedEFTSearchParams searchParams = BlacklistedEFTSearchParams
                .builder()
                .spectrumCoreDivisionId(spectrumCoreDivisionId)
                .billingAccountNumber(billingAccountNumber)
                .soloAccountNumber(soloAccountNumber != null && !soloAccountNumber.isEmpty() ? Long.valueOf(soloAccountNumber) : null)
                .spsTransId(spsTransId)
                .createdBy(createdBy)
                .disabledBy(disabledBy)
                .blacklistStatus(status)
                .routingNumber(routingNumber)
                .accountNumber(accountNumber)
                .returnReasonCode(returnReasonCode)
                .after(dateRangeFrom != null ? dateRangeFrom.atStartOfDay().toInstant(ZoneOffset.UTC) : null)
                .before(dateRangeTo != null ? dateRangeTo.atTime(LocalTime.MAX).toInstant(ZoneOffset.UTC) : null)
                .pageSize(pageSize)
                .pageNumber(pageNumber)
                .divisions(divisionQueryDetails.divisions)
                .invert(divisionQueryDetails.invert)
                .build();


        return blacklist.searchBlacklistedEFT(searchParams);
    }

    @PostMapping("/eft")
    @Permission(permission = PermissionList.CREDIT_SERVICES_BLACKLIST_CREATE)
    public APIResponseStatusModel createBlacklistedEFT(@RequestBody BlacklistedEFTRequestResource blacklistRequest) {
        setPropagationData(); // FIXME

        APIResponseStatusModel response = new APIResponseStatusModel();

        try {
            blacklist.createBlacklistedEFT(blacklistRequest);
            response.success = true;
        } catch (Exception ex) {
            response.success = false;
            response.errorCode = APIResponseErrorCode.UNHANDLED_ERROR;
            response.errorMessage = ex.getMessage();
        }

        return response;
    }

    @DeleteMapping("/eft/{blacklistId}")
    @Permission(permission = PermissionList.CREDIT_SERVICES_BLACKLIST_DISABLE)
    public APIResponseStatusModel disableBlacklistedEFT(@PathVariable String blacklistId) {
        setPropagationData(); // FIXME

        APIResponseStatusModel response = new APIResponseStatusModel();

        try {
            blacklist.disableBlacklistedEFT(Long.valueOf(blacklistId));
            response.success = true;
        } catch (Exception ex) {
            response.success = false;
            response.errorCode = APIResponseErrorCode.UNHANDLED_ERROR;
            response.errorMessage = ex.getMessage();
        }

        return response;
    }

    private void setPropagationData() {
        RequestPropagationData.instance().setUserId(authHandler.getCurrentUserId());
        RequestPropagationData.instance().setClientId("CREDIT_SERVICES_UI");
        RequestPropagationData.instance().setCorrelationId(UUID.randomUUID().toString());
    }
}