package com.charter.payment.creditservices.ui.backend.api.model;

/**
 * AuthenticationResponseResource
 */

import com.charter.payment.creditservices.ui.backend.api.model.constants.AuthenticationResult;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AuthenticationResponseModel {
    @JsonProperty("message")
    private String message;

    @JsonProperty("result")
    private AuthenticationResult result;

    public AuthenticationResponseModel(String message, AuthenticationResult result) {
        this.message = message;
        this.result = result;
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
