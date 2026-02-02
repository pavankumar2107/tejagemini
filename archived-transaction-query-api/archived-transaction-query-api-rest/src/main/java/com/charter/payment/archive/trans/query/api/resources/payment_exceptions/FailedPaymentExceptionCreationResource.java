package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import lombok.Data;
import lombok.ToString;

/**
 * FailedPaymentExceptionCreationResource
 */
@Data
@ToString
public class FailedPaymentExceptionCreationResource {
    private int lineNumber;
    private String failureReason;
}
