package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class RefundFileSummaryResource {
    @JsonProperty("id")
    private long id;
    @JsonProperty("refundFileId")
    private String refundFileId;
    @JsonProperty("totalRecords")
    private int totalRecords;
    @JsonProperty("processedRecords")
    private int processedRecords;
    @JsonProperty("unprocessedRecords")
    private int unprocessedRecords;
    @JsonProperty("failedRefunds")
    private int failedRefunds;
    @JsonProperty("failedRecords")
    private int failedRecords;
    @JsonProperty("filename")
    private String filename;
    @JsonProperty("uploadTimestamp")
    private Instant uploadTimestamp;
    @JsonProperty("uploadedBy")
    private UserResource uploadedBy;
    @JsonProperty("status")
    private RefundFileUploadStatusResource status;
    @JsonProperty("failureDetails")
    private String failureDetails;
    @JsonProperty("parseErrors")
    private List<FailedRefundCreationResource> parseErrors;
}
