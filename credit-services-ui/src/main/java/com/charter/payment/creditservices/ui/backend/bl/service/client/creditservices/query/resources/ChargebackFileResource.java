package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.UserResource;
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

public class ChargebackFileResource {
    @JsonProperty("uploadedBy")

    private UserResource uploadedBy = null;

    @JsonProperty("chargebacks")

    private List<ChargebackRecordResource> chargebacks = new ArrayList<>();

    @NotEmpty
    @JsonProperty("name")

    private String filename = null;
}
