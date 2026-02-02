package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@ToString
@Data
public class ReturnEventResource extends BatchedEntityResource {

    @JsonProperty("returnSource")
    private ReturnSourceResource returnSource;

    @JsonProperty("returnReason")
    private String returnReason;

    @JsonProperty("returnStatus")
    private ReturnStatusResource returnStatus;

    @JsonProperty("returnFileName")
    private String returnFileName;

    @JsonProperty("feeAmountCollected")
    private BigDecimal feeAmountCollected;

    @JsonProperty("returnAmountCollected")
    private BigDecimal returnAmountCollected;

    public ReturnEventResource() {
        super(BatchedEntityTypeResource.RETURN);
    }
}
