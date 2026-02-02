package com.charter.payment.creditservices.ui.backend.bl.auth;

import com.charter.payment.creditservices.ui.backend.api.model.constants.AuthenticationResult;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.OAuth2AccessToken;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.OAuth2AuthenticationToken;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.Role;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.CharterOAuth2Services;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.RolesAndPermissionService;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.UserRolesAndPermissions;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;

@Slf4j
@Service
public class CreditServicesAuthenticationHandler implements AuthenticationHandler {
    private final CharterOAuth2Services charterOAuth2Services;
    private final Boolean enableTestUser;
    private final Boolean allowAuthOverrides;
    private final List<String> pNumberAuthOverrides;

    // TODO: Config?
    private final List<Role> privilegedRoles = Arrays.asList(Role.SUPERVISOR, Role.ADMIN);

    private final RolesAndPermissionService rolesAndPermissionService;

    private String defaultOrg = "Core";

    @Autowired
    public CreditServicesAuthenticationHandler(
            CharterOAuth2Services charterOAuth2Services,
            CreditServicesUIBackendProperties properties,
            RolesAndPermissionService rolesAndPermissionService) {
        this.charterOAuth2Services = charterOAuth2Services;
        this.enableTestUser = properties.getEnableTestUser();
        this.allowAuthOverrides = properties.getAllowAuthOverrides();
        this.pNumberAuthOverrides = properties.getPNumberAuthOverrides();
        this.rolesAndPermissionService = rolesAndPermissionService;
    }

    @Override
    public User getCurrentUser() {
        User user;
        if (this.enableTestUser) {
            user = new User();
            user.setAuthHash("i-am-an-auth-hash");
            user.setCombinedName("Test User");
            user.setEmailAddress("creditservicestestuser@charter.com");
            user.setFirstName("Test");
            user.setLastName("User");
            user.setOAuthUID("oauth-uid-0000-1111");
            user.setPNumber("P0100000");
            user.setCanApproveOwnRefund(false);

            Set<String> roles = new HashSet<>();
            roles.add(Role.AGENT.toString());
            roles.add(Role.SPECIALIST.toString());
            roles.add(Role.SENIOR_SPECIALIST.toString());
            roles.add(Role.SUPERVISOR.toString());
            user.setRoles(roles);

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

            //Feature flag
            //boolean featureFlagIsEnabled = featureFlagUtility.checkIfFeatureFlagIsEnabled("CHASE_ONLINE_ENT_VIEW_DATA");
            boolean featureFlagIsEnabled = true;
            if(featureFlagIsEnabled)
            {
                permissions.add("credit-services.online.platform.viewer");
            }
            else{
                permissions.add("credit-services.legacy.portal.viewer");
            }
//Feature flag
            user.setPermissions(permissions);

            UserRolesAndPermissions userRandP = new UserRolesAndPermissions(roles,permissions);
            Map<String,UserRolesAndPermissions> organizationRolePermissions = new HashMap<>();
            organizationRolePermissions.put("Core",userRandP);
            user.setOrganizationRolePermissions(organizationRolePermissions);
            user.setSelectedOrganization("Core");
        } else {
            SecurityContext securityContext = SecurityContextHolder.getContext();
            user = (User) securityContext.getAuthentication().getPrincipal();
        }
        return user;
    }

    @Override
    public boolean currentUserIsPrivileged() {
        return Optional.ofNullable(getCurrentUser().getRoles())
                .map(roles -> roles.stream().anyMatch(privilegedRoles::contains))
                .orElse(false);
    }

    @Override
    public User updateCurrentUser(String dl) {

        User user = getCurrentUser();

        Optional<List<String>> memberOf = Optional.ofNullable(Arrays.asList(dl));
        Map<String,UserRolesAndPermissions> organizationRoleAndPermissions = rolesAndPermissionService.getRolesAndPermissions(memberOf);

        if(!ObjectUtils.isEmpty(organizationRoleAndPermissions))
        {
            user.setOrganizationRolePermissions(organizationRoleAndPermissions);
            Optional<String> firstAvailableOrg = organizationRoleAndPermissions.keySet().stream().findFirst();
            if( firstAvailableOrg.isPresent()) {
                user.setSelectedOrganization(firstAvailableOrg.get());
                user.setRoles(organizationRoleAndPermissions.get(firstAvailableOrg.get()).getRoles());
                user.setPermissions(organizationRoleAndPermissions.get(firstAvailableOrg.get()).getPermissions());
            }
        }

        return user;
    }

    public User switchUserOrganization(String organization) {
        User user = getCurrentUser();

        UserRolesAndPermissions rolesAndPermissions = user.getOrganizationRolePermissions().get(organization);
        if( rolesAndPermissions != null ) {
            user.setSelectedOrganization(organization);
            user.setRoles(rolesAndPermissions.getRoles());
            user.setPermissions(rolesAndPermissions.getPermissions());
        }

        return user;
    }

    @Override
    public List<String> getActiveDirectoryDlEntry() {
        return rolesAndPermissionService.getActiveDirectoryDlEntryList();
    }

    @Override
    public String getCurrentUserId() {
        // FIXME
        return getCurrentUser().getPNumber();
    }

    public static String getHashBasis(User user, String accessToken) {
        return user.getOAuthUID() + "-" + user.getPNumber() + "-" + accessToken;
    }

    @Override
    public AuthenticationResult handleCallback(HttpServletRequest request, String code, String state) {
        try {
            OAuth2AccessToken accessToken;
            try {
                accessToken = this.charterOAuth2Services.acquireToken(code, state);
            } catch (Exception e) {
                // TODO: Exception handling
                log.error("Error when acquiring token: {}", e.getMessage(), e);
                throw e;
            }

            User user;
            try {
                user = this.charterOAuth2Services.getUserInfo(accessToken);
            } catch (Exception e) {
                // TODO: Exception handling
                log.error("Error when acquiring user info: {}", e.getMessage(), e);
                throw e;
            }

            Set<Role> roles = new HashSet<>();

            if (this.allowAuthOverrides) {
                if (this.pNumberAuthOverrides.contains(user.getPNumber())) {
                    roles.add(Role.AGENT);
                    roles.add(Role.SPECIALIST);
                    roles.add(Role.SENIOR_SPECIALIST);
                    roles.add(Role.SUPERVISOR);
                    roles.add(Role.ADMIN);
                }
            }

            Optional<List<String>> memberOf = Optional.ofNullable(user.getMemberOf());

            Map<String,UserRolesAndPermissions> organizationRoleAndPermissions = rolesAndPermissionService.getRolesAndPermissions(memberOf);

            if(!ObjectUtils.isEmpty(organizationRoleAndPermissions))
            {
                user.setOrganizationRolePermissions(organizationRoleAndPermissions);
                if(user.getOrganizationRolePermissions().containsKey(defaultOrg)){
                    user.setSelectedOrganization(defaultOrg);
                    user.setRoles(organizationRoleAndPermissions.get(defaultOrg).getRoles());
                    user.setPermissions(organizationRoleAndPermissions.get(defaultOrg).getPermissions());
                }
                else {
                    Optional<String> firstAvailableOrg = organizationRoleAndPermissions.keySet().stream().findFirst();
                    if( firstAvailableOrg.isPresent()) {
                        user.setSelectedOrganization(firstAvailableOrg.get());
                        user.setRoles(organizationRoleAndPermissions.get(firstAvailableOrg.get()).getRoles());
                        user.setPermissions(organizationRoleAndPermissions.get(firstAvailableOrg.get()).getPermissions());
                    }
                }
            }

            if (CollectionUtils.isEmpty(user.getRoles()) && CollectionUtils.isEmpty(user.getPermissions())) {
                log.info("User [" + user.getPNumber() + "] failed authentication with DLs: {}", memberOf);
                throw new AccessDeniedException("User [" + user.getPNumber() + "] does not match any of the allowed DLs.");
            }

            List<GrantedAuthority> granted_authorities = new ArrayList<>();
            for (String role : user.getRoles()) {
                granted_authorities.add(new SimpleGrantedAuthority(role));
            }

            String authHash = AES.encrypt(user, accessToken);
            user.setAuthHash(authHash);

            // Build auth request
            OAuth2AuthenticationToken authenticationToken = new OAuth2AuthenticationToken(user, accessToken, granted_authorities);
            CreditServicesAuthenticationProvider authenticationProvider = new CreditServicesAuthenticationProvider();

            // Authenticate the user
            SecurityContext securityContext = SecurityContextHolder.getContext();
            Authentication authentication = authenticationProvider.authenticate(authenticationToken);
            securityContext.setAuthentication(authentication);

            // Create a new session and add the security context.
            HttpSession session = request.getSession(true);
            session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
        } catch (Exception e) {
            log.error("Error when performing auth: {}", e.getMessage(), e);
            return new AuthenticationResult(false, e.getMessage());
        }

        return new AuthenticationResult(true);
    }

    private boolean userMemberOf(User user, List<String> dls) {
        Optional<List<String>> memberOf = Optional.ofNullable(user.getMemberOf());
        return memberOf.map(membership -> membership.stream().map(String::toLowerCase).anyMatch(dls::contains)).orElse(false);
    }
}
