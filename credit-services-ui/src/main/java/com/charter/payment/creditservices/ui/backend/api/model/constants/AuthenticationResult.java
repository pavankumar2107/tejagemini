package com.charter.payment.creditservices.ui.backend.api.model.constants;

import lombok.Data;

/**
 * AuthenticationResultResource
 */
@Data
public class AuthenticationResult {
    public AuthenticationResult(boolean authenticated) {
        this.authenticated = authenticated;
    }

    public AuthenticationResult(boolean authenticated, String errorMessage) {
        this.errorMessage = errorMessage;
        this.authenticated = authenticated;
    }

    private String errorMessage = null;
    private boolean authenticated;
}
