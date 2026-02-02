package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class SiteConfig {
    private ArchivedSiteConfig archived;
    private IncompleteFailedSiteConfig incompleteFailed;
    private MisappliedPaymentsSiteConfig misapplied;
    private RestrictionsSiteConfig restrictions;
    private RefundsSiteConfig refunds;
    private ChargebacksSiteConfig chargebacks;
    private ReturnsSiteConfig returns;
    private GeneralSiteConfig general;
}
