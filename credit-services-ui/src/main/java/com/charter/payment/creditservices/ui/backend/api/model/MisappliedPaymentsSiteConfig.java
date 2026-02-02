package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Builder
@Data
public class MisappliedPaymentsSiteConfig {
    public static final String PORTAL_NAME = "misapplied-payments";
    private BigDecimal approvalThreshold;
    private Integer maxCommentLength;
    private boolean enabled;
}
