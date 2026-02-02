package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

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

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }

    public ReturnEventResource() {
        super(BatchedEntityTypeResource.RETURN);
    }
}
