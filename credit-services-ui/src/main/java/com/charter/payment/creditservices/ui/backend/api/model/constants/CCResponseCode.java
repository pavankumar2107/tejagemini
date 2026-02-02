package com.charter.payment.creditservices.ui.backend.api.model.constants;

public enum CCResponseCode {
    PASS,
    ACCOUNT_INVALID,
    ACCOUNT_DATA,
    CC_CVV_MISMATCH,
    CC_AVS_MISMATCH,
    CC_FRAUD,
    HARD_DECLINE,
    SOFT_DECLINE,
    BAD_ENCRYPTION,
    INVALID_REQUEST,
    SYS_ERROR,
    PROVIDER_SERVICE_ERROR
}
