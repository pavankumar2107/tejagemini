package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class IncompleteFailedSiteConfig {
    public static final String PORTAL_NAME = "incomplete-failed";
    private boolean enabled;
}
