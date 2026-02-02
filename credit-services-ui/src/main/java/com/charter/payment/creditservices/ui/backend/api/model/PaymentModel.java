package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentTransactionStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.TransactionStatus;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Transaction
 */
@Data
public class PaymentModel {
    @JsonProperty("cpsTransId")
    private String cpsTransId;

    @JsonProperty("providerRefTransId")
    private String providerRefTransId;

    @JsonProperty("timestamp")
    private Instant timestamp;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("accountHolderName")
    private NamePartsModel accountHolderName;

    @JsonProperty("payment")
    private PaymentInfoModel payment;

    @JsonProperty("status")
    private TransactionStatus status;

    @JsonProperty("originalStatus")
    private PaymentTransactionStatus originalStatus;

    @JsonProperty("refundable")
    private boolean refundable = true; // TODO: implement this properly

    @JsonProperty("priorReturn")
    private boolean priorReturn = false;

    @JsonProperty("allocations")
    private List<AllocationModel> allocations;

    @JsonProperty("paymentOrigin")
    private Map<String, String> paymentOrigin;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
