package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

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
public class NewChargebackFileResource {
    @JsonProperty("uploadedBy")
    private UserResource uploadedBy = null;

    @JsonProperty("chargebacks")
    private List<NewChargebackRecordResource> chargebacks = new ArrayList<>();

    @NotEmpty
    @JsonProperty("filename")
    private String filename = null;

    @NotEmpty
    @JsonProperty("fileHeaders")
    private String fileHeaders = null;
}
