package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.EFTResponseCode;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * ElectronicFundsTransfer
 */
@Data
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, getterVisibility = JsonAutoDetect.Visibility.NONE, setterVisibility = JsonAutoDetect.Visibility.NONE)
public class ElectronicFundsTransferModel extends PaymentMethodInfoModel {
    @JsonProperty("accountName")
    private String accountHolderName;

    @JsonProperty("routingNumber")
    private String routingNumber;

    @JsonProperty("maskedAccountNumber")
    private String maskedAccountNumber;

    @JsonIgnore
    private String accountNumber;

    @JsonProperty("responseCode")
    private EFTResponseCode responseCode;

    @JsonProperty("return")
    private ElectronicFundsTransferReturnModel EFTReturn = null;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
