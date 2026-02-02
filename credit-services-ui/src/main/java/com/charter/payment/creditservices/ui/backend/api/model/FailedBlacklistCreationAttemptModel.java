package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Data;

@Data
public class FailedBlacklistCreationAttemptModel {
    private String spsTransId;
    private String failureReason;
    private Integer lineNumber;
}
