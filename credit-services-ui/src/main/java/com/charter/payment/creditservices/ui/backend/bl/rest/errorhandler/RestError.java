package com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class RestError extends RuntimeException {
    private final CreditServicesErrorCode errorCode;
    private final String resourceName;
    private boolean isDefault = false;

    public RestError(String message, String resourceName, CreditServicesErrorCode errorCode) {
        super(message);
        this.errorCode = errorCode;
        this.resourceName = resourceName;
    }
    
    public RestError(String message, String resourceName, CreditServicesErrorCode errorCode, boolean isDefault) {
        super(message);
        this.errorCode = errorCode;
        this.resourceName = resourceName;
        this.isDefault = isDefault;
    }

    public static RestError getDefault(String resourceName) {
        return new RestError("An unhandled error occurred", resourceName, CreditServicesErrorCode.SYSTEM_ERROR, true);
    }
}