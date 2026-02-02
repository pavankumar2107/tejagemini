package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Builder
@Data
public class RefundsSiteConfig {
    public static final String PORTAL_NAME = "refunds";
    private BigDecimal approvalThreshold;
    private boolean enabled;
    private int maxNoteSize;
}
