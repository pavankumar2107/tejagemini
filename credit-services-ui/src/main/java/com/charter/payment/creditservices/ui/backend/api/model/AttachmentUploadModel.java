package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.time.Instant;

@Data
public class AttachmentUploadModel {
    private String filename;
    private String associatedEntityId;
    private String data;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
