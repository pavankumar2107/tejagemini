package com.charter.payment.creditservices.ui.backend.api.model.constants;

import com.charter.payment.creditservices.ui.backend.api.model.FileSource;

public enum RefundExceptionSource implements FileSource {
    PRE_AUTH,
    PAYMENT,
    FILE,
    DELIVERY,
    UNKNOWN;
}
