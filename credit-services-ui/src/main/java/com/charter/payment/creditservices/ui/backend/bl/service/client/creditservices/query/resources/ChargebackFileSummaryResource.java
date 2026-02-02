package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class ChargebackFileSummaryResource {
    @JsonProperty("id")
    private Long id;
    @JsonProperty("chargebackFileId")
    private String chargebackFileId;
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
    private ChargebackFileUploadStatusResource status;
    @JsonProperty("failureDetails")
    private String failureDetails;
    @JsonProperty("parseErrors")
    private List<FailedChargebackCreationResource> parseErrors;
}
