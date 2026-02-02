package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import lombok.Data;

@Data
public class FailedChargebackCreationResource {
    private int lineNumber;
    private String failureReason;
    private String rawPde;
}