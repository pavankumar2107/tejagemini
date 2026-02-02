package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.LogType;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

/**
 * Transaction
 */
@Data
@Validated
public class LogModel {
    private String refundRequestId;
    private String requestLogId;
    private Instant timestamp;
    private BasicUserModel user;

    @NotBlank
    private LogType type;

    @NotBlank
    private String notes;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
