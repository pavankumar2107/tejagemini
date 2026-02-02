package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigInteger;
import java.time.Instant;

/**
 * Transaction
 */
@Data
public class AttachmentModel {
    @JsonProperty("refund_request_id")
    private String refundRequestId;

    @JsonProperty("attachment_id")
    private String attachmentId;

    private String filename;

    @JsonProperty("download_URL")
    private String downloadURL;

    @JsonProperty("file_size")
    private BigInteger fileSize;

    @JsonProperty("upload_timestamp")
    private Instant uploadTimestamp;

    private BasicUserModel uploader;

    private String comments;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}