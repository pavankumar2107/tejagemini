package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.AdjustmentType;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Allocation
 */
@Data
public class AllocationModel {
    @JsonProperty("scDivId")
    private String scDivId;

    @JsonProperty("ban")
    private String ban;

    @JsonProperty("amount")
    private BigDecimal amount;
    private BigDecimal originalAmount;

    @JsonProperty("billerInstanceId")
    private String billerInstanceId;

    @JsonProperty("subAccountNumber")
    private String subAccountNumber;

    @JsonProperty("soloAccountNumber")
    private String soloAccountNumber;

    @JsonProperty("adjustmentType")
    private AdjustmentType adjustmentType;

    @JsonProperty("billerNotifications")
    private List<BillerNotificationModel> billerNotifications = new ArrayList<>();

    @JsonProperty("reversals")
    private List<AllocationReversalModel> reversals = null;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }

    @Override
    public boolean equals(Object obj){
        if(obj == null){
            return false;
        }

        if(this == obj)
        {
            return true;
        }

        AllocationModel allocation = (AllocationModel) obj;

        if(Objects.equals(this.getScDivId(),allocation.getScDivId())
                && Objects.equals(this.getBan(),allocation.getBan())
                && Objects.equals(this.getBillerInstanceId(),allocation.getBillerInstanceId())){
           return true;
        }
        else {
            return false;
        }
    }
}
