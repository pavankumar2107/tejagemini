package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

/**
 * BillingAccount
 */
@Data
public class BillingAccountResource {
    @JsonProperty("name")
    private NameResource name = null;

    @JsonProperty("address")
    private AddressResource address = null;

    @JsonProperty("customerIdentity")
    private CustomerIdentityResource customerIdentity = null;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
