package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackFileUploadStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class CreditCardChargebackFileUploadRecordModel {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("chargeback_file_upload_id")
    private String chargebackFileId;

    @JsonProperty("total_records_count")
    private int totalRecordsCount;

    @JsonProperty("processed_records_count")
    private int processedRecordsCount;

    @JsonProperty("unprocessed_records_count")
    private int unprocessedRecordsCount;

    @JsonProperty("failed_refunds_records_count")
    private int failedRefundsCount;

    @JsonProperty("failed_records_count")
    private int failedRecordsCount;

    @JsonProperty("unprocessed_file_download_url")
    private String unprocessedFileDownloadURL;

    @JsonProperty("filename")
    private String filename;

    @JsonProperty("upload_timestamp")
    private Instant uploadTimestamp;

    @JsonProperty("uploader")
    private BasicUserModel uploader;

    @JsonProperty("status")
    private ChargebackFileUploadStatus status;

    @JsonProperty("error_details")
    private String failureDetails;

    @JsonProperty("parse_errors")
    private List<UploadParseError> parseErrors;

    @JsonProperty("processed_report_available")
    private boolean processedReportAvailable;
}
