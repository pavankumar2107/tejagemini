package com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource;

import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class UserRolesAndPermissions {
    private Set<String> roles;
    private Set<String> permissions;

    public UserRolesAndPermissions(Set<String> roles, Set<String> permissions) {
        this.roles = roles;
        this.permissions = permissions;
    }
}
