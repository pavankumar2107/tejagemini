package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import lombok.Data;

@Data
public class FailedRefundCreationResource {
    private int lineNumber;
    private String failureReason;
}
