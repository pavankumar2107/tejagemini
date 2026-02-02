package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.List;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * ReturnFileSummaryResource
 */
@Data
public class ReturnFileSummaryResource {
    @JsonProperty("id")
    private Long id;

    @JsonProperty("returnFileId")
    private String returnFileId;

    @JsonProperty("totalRecords")
    private int totalRecords;

    @JsonProperty("processedRecords")
    private int processedRecords;

    @JsonProperty("unprocessedRecords")
    private int unprocessedRecords;

    @JsonProperty("failedRecords")
    private int failedRecords;

    @JsonProperty("filename")
    private String filename;

    @JsonProperty("uploadTimestamp")
    private Instant uploadTimestamp;

    @JsonProperty("uploadedBy")
    private UserResource uploadedBy;

    @JsonProperty("status")
    private FileUploadStatusResource status = FileUploadStatusResource.SUCCESS;

    @JsonProperty("failureDetails")
    private String failureDetails;

    @JsonProperty("parseErrors")
    private List<FailedPaymentExceptionCreationResource> parseErrors;

    public void setParseErrors(List<FailedPaymentExceptionCreationResource> parseErrors) {
        this.parseErrors = parseErrors;
        if (!isEmpty(parseErrors))
            this.failedRecords = parseErrors.size();
    }

    @JsonProperty("returnSource")
    private ReturnSourceResource returnSource = null;
}