package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;

import java.time.Instant;
import java.util.List;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * ReturnFileSummaryResource
 */
@Data
@ToString
public class ReturnFileSummaryResource {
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