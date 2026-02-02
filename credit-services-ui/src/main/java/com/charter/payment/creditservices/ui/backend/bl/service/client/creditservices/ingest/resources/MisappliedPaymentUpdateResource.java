package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.fasterxml.jackson.annotation.JsonProperty;


import lombok.Data;

@Data
public class MisappliedPaymentUpdateResource {

    @JsonProperty("approvedBy")
    private UserResource approvedBy;

    @JsonProperty("approved")
    private Boolean approved;
}