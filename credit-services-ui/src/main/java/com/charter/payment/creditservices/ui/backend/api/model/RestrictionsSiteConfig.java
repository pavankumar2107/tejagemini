package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Builder
@Data
public class RestrictionsSiteConfig {
    public static final String PORTAL_NAME = "restrictions";
    private List<String> restrictionExpiryUpdateReasons;
    private Integer maxNoteSize;
    private boolean enabled;
}
