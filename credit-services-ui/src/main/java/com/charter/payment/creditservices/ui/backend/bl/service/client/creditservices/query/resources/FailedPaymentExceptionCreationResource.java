package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import lombok.Data;

/**
 * FailedPaymentExceptionCreationResource
 */
@Data
public class FailedPaymentExceptionCreationResource {
    private int lineNumber;
    private String failureReason;
}
