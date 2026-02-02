package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * Refund
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RefundSubmissionModel extends RefundModel {
    private List<AttachmentModel> attachments;
    private List<String> attachmentData;
    private List<LogModel> logs;
}
