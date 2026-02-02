package com.charter.payment.creditservices.ui.backend.api.model.validator.permission;

import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.PermissionList;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Permission {
    PermissionList permission() default PermissionList.CREDIT_SERVICES_TESTING_TESTER;
}
