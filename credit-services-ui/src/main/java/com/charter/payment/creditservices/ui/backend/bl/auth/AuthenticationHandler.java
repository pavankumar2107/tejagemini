package com.charter.payment.creditservices.ui.backend.bl.auth;

import com.charter.payment.creditservices.ui.backend.api.model.constants.AuthenticationResult;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * AuthenticationHandler
 */
public interface AuthenticationHandler {
    User getCurrentUser();
    String getCurrentUserId();
    AuthenticationResult handleCallback(HttpServletRequest request, String code, String state) throws Exception;
    boolean currentUserIsPrivileged();
    User updateCurrentUser(String dl);
    List<String> getActiveDirectoryDlEntry();
}
