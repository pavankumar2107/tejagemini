package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

@Data
public class UploadParseError {
    int line;
    String message;
    String rawPde;
    String spsTransId;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
