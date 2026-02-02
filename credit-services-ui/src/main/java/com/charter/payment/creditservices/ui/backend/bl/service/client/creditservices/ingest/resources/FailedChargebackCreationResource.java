package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import lombok.Data;

@Data
public class FailedChargebackCreationResource {
    private int lineNumber;
    private String failureReason;
}