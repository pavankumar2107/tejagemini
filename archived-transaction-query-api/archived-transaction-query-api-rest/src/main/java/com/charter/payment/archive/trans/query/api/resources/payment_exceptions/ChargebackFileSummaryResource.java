package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;

import java.time.Instant;
import java.util.List;

@Data
@ToString
public class ChargebackFileSummaryResource {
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
