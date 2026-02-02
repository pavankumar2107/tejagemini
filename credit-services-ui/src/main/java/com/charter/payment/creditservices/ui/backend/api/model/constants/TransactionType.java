package com.charter.payment.creditservices.ui.backend.api.model.constants;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * TransactionType
 */
public enum TransactionType {
    FDP_OTP,
    RECURRING,
    ALL;

    public static TransactionType fromResource(String s) {
        return isEmpty(s) ? ALL : TransactionType.valueOf(s);
    }
}