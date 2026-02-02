package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;


/**
 * Attachment
 */
@Data
@Validated
public class NewRefundFileModel {
    @JsonProperty("uploadedBy")
    private User uploadedBy = null;

    @JsonProperty("refunds")
    private List<RefundModel> refunds = new ArrayList<>();

    @NotEmpty
    @JsonProperty("filename")
    private String filename = null;

    @NotEmpty
    @JsonProperty("fileHeaders")
    private String fileHeaders = null;
}
