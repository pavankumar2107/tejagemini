package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.BlacklistFileStatus;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
public class BlacklistFileModel {
    private Long id;

    private String filename;

    private String fileHeaders;

    private String createdByCorrelationId;

    private Instant uploadedAt;

    private Instant updatedAt;

    private BlacklistFileStatus fileStatus = null;

    private String uploadedBy;

    private List<FailedBlacklistCreationAttemptModel> failedRecords = new ArrayList<>();

    private int failedBlacklistCount;

    private int successfulBlacklistCount;
}
