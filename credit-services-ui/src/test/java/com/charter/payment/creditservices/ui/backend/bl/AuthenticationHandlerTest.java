package com.charter.payment.creditservices.ui.backend.bl;

import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.Role;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.reports.mapper.TransactionSearchResultsReportMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.CharterOAuth2Services;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.RolesAndPermissionService;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.UserRolesAndPermissions;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.test.context.junit4.SpringRunner;

import java.security.Security;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = {CreditServicesAuthenticationHandler.class})
@RunWith(SpringRunner.class)
public class AuthenticationHandlerTest {


    @MockBean
    CharterOAuth2Services charterOAuth2Services;
    @MockBean
    CreditServicesUIBackendProperties properties;
    @MockBean
    RolesAndPermissionService rolesAndPermissionService;
    @MockBean
    SecurityContextHolder securityContextHolder;
    @MockBean
    Authentication authentication;
    @MockBean
    SecurityContext securityContext;




    @Autowired
    CreditServicesAuthenticationHandler authHandler;

    @Test
    public void currentUserInCoreShouldHaveCoreSelectedOrganization() throws Exception {
        SecurityContextHolder.setContext(securityContext);
        Set<String> roles = new HashSet<>();
        roles.add(Role.AGENT.toString());
        roles.add(Role.SPECIALIST.toString());
        roles.add(Role.SENIOR_SPECIALIST.toString());
        roles.add(Role.SUPERVISOR.toString());

        Set<String> permissions = new HashSet<>();

        permissions.add("credit-services.blacklist.disable");
        permissions.add("credit-services.refunds.handle-approval");
        permissions.add("credit-services.restrictions.create");
        permissions.add("credit-services.chargeback.handle-inquiry");
        permissions.add("credit-services.refunds.full-reversal");
        permissions.add("credit-services.returns.reverse-fee");
        permissions.add("credit-services.chargeback.handle-manual-allocation");
        permissions.add("credit-services.chargeback.set-representment-status");
        permissions.add("credit-services.global.read");
        permissions.add("credit-services.returns.create");
        permissions.add("credit-services.refunds.create");
        permissions.add("credit-services.refunds.partial-reversal");
        permissions.add("credit-services.returns.handle-exception");
        permissions.add("credit-services.blacklist.create");
        permissions.add("credit-services.misapplied-payments.handle-approval");
        permissions.add("credit-services.refunds.update");
        permissions.add("credit-services.misapplied-payments.create");
        permissions.add("credit-services.testing.tester");
        permissions.add("credit-services.chargeback.create");
        permissions.add("credit-services.refunds.handle-exception");
        permissions.add("credit-services.refunds.handle-rejected-approval");
        permissions.add("credit-services.restrictions.update");

        UserRolesAndPermissions rolesAndPermissions = new UserRolesAndPermissions(roles, permissions);

        Map<String, UserRolesAndPermissions> userOrganizationRolesAndPermissions = new HashMap<>();
        userOrganizationRolesAndPermissions.put("Reach", rolesAndPermissions);
        userOrganizationRolesAndPermissions.put("Core", rolesAndPermissions);
        User user = new User();
        user.setOrganizationRolePermissions(userOrganizationRolesAndPermissions);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(user);


        Assert.assertNull(authHandler.getCurrentUser().getSelectedOrganization());
    }

    @Test
    public void currentUserInReachShouldHaveReachSelectedOrganization() throws Exception {
        SecurityContextHolder.setContext(securityContext);
        Set<String> roles = new HashSet<>();
        roles.add(Role.AGENT.toString());
        roles.add(Role.SPECIALIST.toString());
        roles.add(Role.SENIOR_SPECIALIST.toString());
        roles.add(Role.SUPERVISOR.toString());

        Set<String> permissions = new HashSet<>();

        permissions.add("credit-services.blacklist.disable");
        permissions.add("credit-services.refunds.handle-approval");
        permissions.add("credit-services.restrictions.create");
        permissions.add("credit-services.chargeback.handle-inquiry");
        permissions.add("credit-services.refunds.full-reversal");
        permissions.add("credit-services.returns.reverse-fee");
        permissions.add("credit-services.chargeback.handle-manual-allocation");
        permissions.add("credit-services.chargeback.set-representment-status");
        permissions.add("credit-services.global.read");
        permissions.add("credit-services.returns.create");
        permissions.add("credit-services.refunds.create");
        permissions.add("credit-services.refunds.partial-reversal");
        permissions.add("credit-services.returns.handle-exception");
        permissions.add("credit-services.blacklist.create");
        permissions.add("credit-services.misapplied-payments.handle-approval");
        permissions.add("credit-services.refunds.update");
        permissions.add("credit-services.misapplied-payments.create");
        permissions.add("credit-services.testing.tester");
        permissions.add("credit-services.chargeback.create");
        permissions.add("credit-services.refunds.handle-exception");
        permissions.add("credit-services.refunds.handle-rejected-approval");
        permissions.add("credit-services.restrictions.update");

        UserRolesAndPermissions rolesAndPermissions = new UserRolesAndPermissions(roles, permissions);

        Map<String, UserRolesAndPermissions> userOrganizationRolesAndPermissions = new HashMap<>();
        userOrganizationRolesAndPermissions.put("Reach", rolesAndPermissions);
        User user = new User();
        user.setOrganizationRolePermissions(userOrganizationRolesAndPermissions);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(user);


        Assert.assertNull(authHandler.getCurrentUser().getSelectedOrganization());
    }

    @Test
    public void currentUserWithNoOrganizationHasNullSelectedOrganization() throws Exception {
        SecurityContextHolder.setContext(securityContext);
        Set<String> roles = new HashSet<>();
        roles.add(Role.AGENT.toString());
        roles.add(Role.SPECIALIST.toString());
        roles.add(Role.SENIOR_SPECIALIST.toString());
        roles.add(Role.SUPERVISOR.toString());

        Set<String> permissions = new HashSet<>();

        permissions.add("credit-services.blacklist.disable");
        permissions.add("credit-services.refunds.handle-approval");
        permissions.add("credit-services.restrictions.create");
        permissions.add("credit-services.chargeback.handle-inquiry");
        permissions.add("credit-services.refunds.full-reversal");
        permissions.add("credit-services.returns.reverse-fee");
        permissions.add("credit-services.chargeback.handle-manual-allocation");
        permissions.add("credit-services.chargeback.set-representment-status");
        permissions.add("credit-services.global.read");
        permissions.add("credit-services.returns.create");
        permissions.add("credit-services.refunds.create");
        permissions.add("credit-services.refunds.partial-reversal");
        permissions.add("credit-services.returns.handle-exception");
        permissions.add("credit-services.blacklist.create");
        permissions.add("credit-services.misapplied-payments.handle-approval");
        permissions.add("credit-services.refunds.update");
        permissions.add("credit-services.misapplied-payments.create");
        permissions.add("credit-services.testing.tester");
        permissions.add("credit-services.chargeback.create");
        permissions.add("credit-services.refunds.handle-exception");
        permissions.add("credit-services.refunds.handle-rejected-approval");
        permissions.add("credit-services.restrictions.update");

        UserRolesAndPermissions rolesAndPermissions = new UserRolesAndPermissions(roles, permissions);

        Map<String, UserRolesAndPermissions> userOrganizationRolesAndPermissions = new HashMap<>();
        User user = new User();
        user.setOrganizationRolePermissions(userOrganizationRolesAndPermissions);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(user);


        Assert.assertNull(authHandler.getCurrentUser().getSelectedOrganization());
    }
}
