package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.ReturnReasonCodeService;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.OrganizationDivisions;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import com.charter.payment.creditservices.ui.backend.config.OrganizationConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.FeatureFlagConstants;

@RestController
@RequestMapping("/api/configuration")
public class CreditServicesUIBackendSiteConfigController {
    @Value("${PROCESS_INSTANCE_ID}")
    private String environment;

    private final ReturnReasonCodeService reasonCodeService;
    private final CreditServicesUIBackendProperties properties;
    private final CreditServicesOps creditServicesOps;
    private final AuthenticationHandler authHandler;
    private final OrganizationDivisions organizationDivisions;
    private final OrganizationConfiguration organizationConfiguration;
    private final ServiceConfigPropertyHelperServices serviceConfigPropertyHelperServices;

    @Autowired
    public CreditServicesUIBackendSiteConfigController(
            CreditServicesUIBackendProperties creditServicesUIBackendProperties,
            ReturnReasonCodeService reasonCodeService,
            CreditServicesOps creditServicesOps,
            AuthenticationHandler authHandler,
            OrganizationDivisions organizationDivisions,
            OrganizationConfiguration organizationConfiguration, ServiceConfigPropertyHelperServices serviceConfigPropertyHelperServices
    ) {
        this.properties = creditServicesUIBackendProperties;
        this.reasonCodeService = reasonCodeService;
        this.creditServicesOps = creditServicesOps;
        this.authHandler = authHandler;
        this.organizationDivisions = organizationDivisions;
        this.organizationConfiguration = organizationConfiguration;
        this.serviceConfigPropertyHelperServices = serviceConfigPropertyHelperServices;
    }

    @GetMapping("/all")
    public SiteConfig getAllSiteConfig() {
        String[] activeDivisionIds = creditServicesOps.getActiveDivisionIds().toArray(new String[0]);
        Arrays.sort(activeDivisionIds);
        boolean featureFlagEnabled = serviceConfigPropertyHelperServices.isFeatureEnable(FeatureFlagConstants.CHASE_ONLINE_FEATURE_CODE);
        String userOrganizationChoice = authHandler.getCurrentUser().getSelectedOrganization();
        List<String> availableDivisions = organizationDivisions.getOrganizationDivisions(userOrganizationChoice).get(userOrganizationChoice);
        OrganizationConfiguration.OrgConfigs orgConfigs = organizationConfiguration.getOrganizationConfigurations(authHandler.getCurrentUser().getSelectedOrganization());

//        String[] activeDivisionIds = creditServicesOps.getActiveDivisionIds().toArray(new String[0]);
//        String[] activeDivisionIds = {"KAC.8347","CHTR.8345","RCH,001"};
//        Arrays.sort(activeDivisionIds);
//        boolean featureFlagEnabled = serviceConfigPropertyHelperServices.isFeatureEnable(FeatureFlagConstants.CHASE_ONLINE_FEATURE_CODE);
//        String userOrganizationChoice = authHandler.getCurrentUser().getSelectedOrganization();
//        //List<String> availableDivisions = organizationDivisions.getOrganizationDivisions(userOrganizationChoice).get(userOrganizationChoice);
//        List<String> availableDivisions = new ArrayList<>();
//        availableDivisions.add("KAC.8347");
//        availableDivisions.add("CHTR.8345");
//        availableDivisions.add("RCH,001");
//        //OrganizationConfiguration.OrgConfigs orgConfigs = organizationConfiguration.getOrganizationConfigurations(authHandler.getCurrentUser().getSelectedOrganization());
//        List<String> port = new ArrayList<>();
//        port.add("reach");
//        port.add("core");
//        OrganizationConfiguration.OrgConfigs orgConfigs = new OrganizationConfiguration.OrgConfigs();
//        orgConfigs.setPortals(port);

        return SiteConfig.builder()
                .refunds(
                        RefundsSiteConfig.builder()
                                .approvalThreshold(orgConfigs.getRefundApprovalThreshold())
                                .enabled(orgConfigs.getPortals().contains(RefundsSiteConfig.PORTAL_NAME))
                                .maxNoteSize(properties.getRefundsMaxNoteSize())
                                .build())
                .chargebacks(
                        ChargebacksSiteConfig.builder()
                                .chargebackAllowSubsequentStatusChangeThresholdSeconds(properties.getChargebackAllowSubsequentStatusChangeThresholdSeconds())
                                .enabled(orgConfigs.getPortals().contains(RefundsSiteConfig.PORTAL_NAME))
                                .build())
                .returns(
                        ReturnsSiteConfig.builder()
                                .returnReasons(reasonCodeService.getReturnReasons())
                                .enabled(orgConfigs.getPortals().contains(ReturnsSiteConfig.PORTAL_NAME))
                                .maxCommentLength(properties.getReturnsMaxCommentLength())
                                .build())
                .restrictions(
                        RestrictionsSiteConfig.builder()
                                .restrictionExpiryUpdateReasons(properties.getRestrictionExpiryUpdateReasons())
                                .maxNoteSize(properties.getRestrictionsMaxNoteLength())
                                .enabled(orgConfigs.getPortals().contains(RestrictionsSiteConfig.PORTAL_NAME))
                                .build())
                .misapplied(
                        MisappliedPaymentsSiteConfig.builder()
                                .approvalThreshold(properties.getMisappliedPaymentApprovalThreshold())
                                .maxCommentLength(properties.getMisappliedPaymentMaxCommentLength())
                                .enabled(orgConfigs.getPortals().contains(MisappliedPaymentsSiteConfig.PORTAL_NAME))
                                .build())
                .archived(
                        ArchivedSiteConfig.builder()
                                .enabled(orgConfigs.getPortals().contains(ArchivedSiteConfig.PORTAL_NAME))
                                .build())
                .incompleteFailed(
                        IncompleteFailedSiteConfig.builder()
                                .enabled(orgConfigs.getPortals().contains(IncompleteFailedSiteConfig.PORTAL_NAME))
                                .build())
                .general(GeneralSiteConfig.builder()
                        .pageSize(properties.getPagination().getDefaultPageSize())
                        .activeDivisionIds(DivisionUtility.crossJoin(Arrays.stream(activeDivisionIds).toList(), availableDivisions))
                        .restrictedDivisionIds(DivisionUtility.crossJoin(creditServicesOps.getRestrictedDivisionIds(), availableDivisions))
                        .transactionResearchMonthsLimit(properties.getTransactionResearchMonthsLimit())
                        .environment(environment)
                        .featureFlag(featureFlagEnabled)
                        .build())
                .build();
    }
}
