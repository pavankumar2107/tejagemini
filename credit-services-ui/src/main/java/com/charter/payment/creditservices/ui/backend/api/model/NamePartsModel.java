package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class NamePartsModel {
    public String forename;
    public String surname;

    @JsonProperty("combined_name")
    public String combinedName;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
