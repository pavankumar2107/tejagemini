package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * Attachment
 */
@Data
@Validated
public class NewChargebackFileModel {
    @JsonProperty("uploadedBy")
    private User uploadedBy = null;

    @JsonProperty("chargebacks")
    private List<Map<String, Object>> chargebacks = new ArrayList<>(); // List<NewChargebackRecordResource>

    @NotEmpty
    @JsonProperty("filename")
    private String filename = null;

    @NotEmpty
    @JsonProperty("fileHeaders")
    private String fileHeaders = null;
}
