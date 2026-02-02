package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.CCType;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Transaction
 */
@Data
public class CreditCardModel extends PaymentMethodInfoModel {
    @JsonProperty("cardName")
    private String cardName;

    @JsonProperty("cardType")
    private CCType cardType;

    @JsonProperty("cardLastFour")
    private String cardLastFour;

    @JsonProperty("cardExpDate")
    private YearMonthModel cardExpDate;

    @JsonProperty("cardAuth")
    private CreditCardAuthModel cardAuth;

    @JsonProperty("cardAuthReversal")
    private CreditCardAuthReversalModel cardAuthReversal;

    @JsonProperty("cardChargebacks")
    private List<CreditCardChargebackModel> cardChargebacks = new ArrayList<>();

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
