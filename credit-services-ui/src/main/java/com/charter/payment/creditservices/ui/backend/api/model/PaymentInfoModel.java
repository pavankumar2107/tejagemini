package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentDepositType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodIdentifier;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * PaymentInfo
 */
@Data
public class PaymentInfoModel {
    @JsonProperty("paymentMethodIdentifier")
    private PaymentMethodIdentifier paymentMethodIdentifier;

    @JsonProperty("paymentMethodInfo")
    private PaymentMethodInfoModel paymentMethodInfo;

    @JsonProperty("paymentDepositType")
    private PaymentDepositType paymentDepositType;

    @JsonProperty("channel")
    private String channel;

    private String spmId;

    private PaymentTransactionResultModel result;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
