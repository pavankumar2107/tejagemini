package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Builder
@Data
public class ArchivedSiteConfig {
    public static final String PORTAL_NAME = "archived";
    private boolean enabled;
}
