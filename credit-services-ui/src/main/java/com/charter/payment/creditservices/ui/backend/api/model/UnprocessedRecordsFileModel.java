package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

@Data
public class UnprocessedRecordsFileModel {
    String[] data;
    String filename;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
