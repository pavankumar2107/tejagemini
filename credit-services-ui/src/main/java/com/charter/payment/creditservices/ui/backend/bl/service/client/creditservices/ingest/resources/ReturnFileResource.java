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
public class ReturnFileResource {
    private String chargebackFileId;

    @JsonProperty("uploadedBy")
    private UserResource uploadedBy;

    @JsonProperty("returns")
    private List<ReturnRecordResource> returns = new ArrayList<>();

    @NotEmpty
    @JsonProperty("name")
    private String filename;
}
