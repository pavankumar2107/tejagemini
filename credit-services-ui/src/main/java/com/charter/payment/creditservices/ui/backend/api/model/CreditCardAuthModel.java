package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.AVSResponseCode;
import com.charter.payment.creditservices.ui.backend.api.model.constants.CCResponseCode;
import com.charter.payment.creditservices.ui.backend.api.model.constants.CVVResponseCode;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * CreditCardAuth
 */
@Data
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE)
public class CreditCardAuthModel {
    @JsonProperty("authTransId")
    private String authTransId;

    @JsonProperty("authToken")
    private String authToken;

    @JsonProperty("authCode")
    private String authCode;

    @JsonProperty("responseCode")
    private CCResponseCode responseCode;

    @JsonProperty("AVSResponseCode")
    private AVSResponseCode AVSResponseCode;

    @JsonProperty("CVVResponseCode")
    private CVVResponseCode CVVResponseCode;

    private boolean providerIndicatedPrepaid;

    private boolean reloadableCard;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
