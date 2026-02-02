package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Builder
@Data
public class ChargebacksSiteConfig {
    public static final String PORTAL_NAME = "chargebacks";
    private Integer chargebackAllowSubsequentStatusChangeThresholdSeconds;
    private boolean enabled;
}
