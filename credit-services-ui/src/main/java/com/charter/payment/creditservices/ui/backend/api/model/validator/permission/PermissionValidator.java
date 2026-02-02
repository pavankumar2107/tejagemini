package com.charter.payment.creditservices.ui.backend.api.model.validator.permission;

import com.charter.payment.creditservices.ui.backend.bl.auth.AuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.Set;

@Aspect
@Component
public class PermissionValidator {

    private final AuthenticationHandler authHandler;

    public PermissionValidator(AuthenticationHandler authHandler) {
        this.authHandler = authHandler;
    }

    @Pointcut(value = "execution(* *.*(..))")
    public void allMethods() {

    }

    @Around("@annotation(Permission)")
    public Object validatePermission(ProceedingJoinPoint joinPoint) throws Throwable{

        Object[] args = joinPoint.getArgs();
        User user = authHandler.getCurrentUser();
        Set<String> userPermissions = user.getPermissions();
        Permission permissionStr = ((MethodSignature) joinPoint.getSignature()).getMethod().getAnnotation(Permission.class);
        if(userPermissions.contains(permissionStr.permission().value)) {
            //Good to go.
            Object result = joinPoint.proceed(); // the return value
            return result;
        }
         else {
             throw new AccessDeniedException(String.format("Required permission: %s not found!", permissionStr));
         }
    }

}
