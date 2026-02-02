package com.charter.payment.archive.persist.resource;

//import com.charter.payment.creditservices.ui.backend.api.model.constants.AdjustmentType;
//import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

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

    @JsonProperty("originalAmount")
    private BigDecimal originalAmount;

    @JsonProperty("billerInstanceId")
    private String billerInstanceId;

    @JsonProperty("subAccountNumber")
    private String subAccountNumber;

    @JsonProperty("soloAccountNumber")
    private String soloAccountNumber;

    @Override
    public boolean equals(Object obj){
        if(obj == null || getClass() != obj.getClass()){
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

    @Override
    public int hashCode(){
        return Objects.hash(this.getScDivId(), this.getBan(), this.getBillerInstanceId());
    }
}
