package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class BasicUserModel {
    @JsonProperty("ID")
    public String userId;

    public NamePartsModel name;

    @JsonProperty("email_address")
    public String emailAddress;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}

