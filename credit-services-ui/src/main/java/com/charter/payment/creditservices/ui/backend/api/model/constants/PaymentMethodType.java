package com.charter.payment.creditservices.ui.backend.api.model.constants;

import java.util.Arrays;
import java.util.List;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * PaymentMethodType
 */
public enum PaymentMethodType {
    CC,
    EFT,
    ALL;

    public static PaymentMethodType fromResource(String s) {
        return isEmpty(s) ? ALL : PaymentMethodType.valueOf(s);
    }

    public static List<PaymentMethodType> getDefaultPaymentMethodTypes() {
        return Arrays.asList(EFT, CC);
    }
}