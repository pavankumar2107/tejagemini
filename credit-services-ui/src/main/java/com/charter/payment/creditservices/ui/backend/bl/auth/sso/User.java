package com.charter.payment.creditservices.ui.backend.bl.auth.sso;

import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.UserRolesAndPermissions;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.Objects.isNull;

@Data
public class User {
    private String oAuthUID;
    private String pNumber;
    private String combinedName;
    private String firstName;
    private String lastName;
    private String emailAddress;
    private String authHash;
    private List<String> memberOf;
    private String title;
    private String department;
    private Map<String,UserRolesAndPermissions> organizationRolePermissions;
    private String selectedOrganization;
    private Set<String> roles;
    private Set<String> permissions;
    private boolean canApproveOwnRefund;

    public User() {}

    public User(String oAuthUID, String pNumber, String combinedName, String firstName, String lastName,
                String emailAddress, String authHash, Set<String> roles, Set<String> permissions, String selectedOrganization)
    {
        this.oAuthUID = oAuthUID;
        this.pNumber = pNumber;
        this.combinedName = combinedName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.emailAddress = emailAddress;
        this.authHash = authHash;
        this.roles = roles;
        this.permissions = permissions;
        this.selectedOrganization = selectedOrganization;
        this.canApproveOwnRefund = false;
    }

    public void setAuthHash(String hash) {
        if (this.authHash == null) {
            this.authHash = hash;
        } else {
            throw new RuntimeException("Auth hash is already set and cannot be modified!");
        }
    }

    public boolean match(String oauthUID, String authHash) {
        return (!isNull(this.oAuthUID) && this.oAuthUID.equals(oauthUID))
                && (!isNull(this.authHash) && this.authHash.equals(authHash));
    }
}

