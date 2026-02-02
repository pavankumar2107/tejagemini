package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class FailedChargebackCreationResource {
    private int lineNumber;
    private String failureReason;
}