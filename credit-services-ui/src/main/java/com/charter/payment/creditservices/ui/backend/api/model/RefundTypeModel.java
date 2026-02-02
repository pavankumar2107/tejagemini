package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * RefundType
 */
@Data
public class RefundTypeModel {
    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("weight")
    private Long weight;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
