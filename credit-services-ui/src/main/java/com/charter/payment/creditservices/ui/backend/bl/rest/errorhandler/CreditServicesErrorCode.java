package com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler;

import org.springframework.http.HttpStatus;

public enum CreditServicesErrorCode {
    SYSTEM_ERROR(false, HttpStatus.INTERNAL_SERVER_ERROR),
    VALIDATION_ERROR(true, HttpStatus.BAD_REQUEST),
    DUPLICATE_UPLOAD_ERROR(true, HttpStatus.BAD_REQUEST),
    HTTP_METHOD_NOT_ALLOWED(false, HttpStatus.INTERNAL_SERVER_ERROR);

    private final boolean allowPropagationToEndUser;
    private final HttpStatus responseStatus;


    CreditServicesErrorCode(boolean allowPropagationToEndUser, HttpStatus responseStatus) {
        this.allowPropagationToEndUser = allowPropagationToEndUser;
        this.responseStatus = responseStatus;
    }

    public boolean getAllowPropagationToEndUser() {
        return allowPropagationToEndUser;
    }

    public HttpStatus getResponseStatus() {
        return responseStatus;
    }
}
