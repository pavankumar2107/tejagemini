package com.charter.payment.creditservices.ui.backend.api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class GeneralSiteConfig {
    @JsonProperty("page_size")
    private int pageSize;
    private List<String> restrictedDivisionIds;
    private List<String> activeDivisionIds;
    private int transactionResearchMonthsLimit;
    private String environment;
    private boolean featureFlag;
}
