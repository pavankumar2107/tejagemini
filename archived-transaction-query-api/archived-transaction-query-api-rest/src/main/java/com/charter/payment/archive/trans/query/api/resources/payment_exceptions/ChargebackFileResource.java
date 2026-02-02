package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.ToString;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;


/**
 * Attachment
 */
@Data
@Validated
@ToString
public class ChargebackFileResource {
    @JsonProperty("uploadedBy")

    private UserResource uploadedBy = null;

    @JsonProperty("chargebacks")

    private List<ChargebackRecordResource> chargebacks = new ArrayList<>();

    @NotEmpty
    @JsonProperty("name")

    private String filename = null;
}
