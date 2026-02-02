package com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission;

import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.UserRolesAndPermissions;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface RolesAndPermissionService {

    Map<String, UserRolesAndPermissions> getRolesAndPermissions(Optional<List<String>> memberOf);

    List<String> getActiveDirectoryDlEntryList();
}
