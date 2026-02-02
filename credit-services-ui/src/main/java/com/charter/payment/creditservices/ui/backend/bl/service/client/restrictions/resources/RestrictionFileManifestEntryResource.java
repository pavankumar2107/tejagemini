package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetTime;

public class RestrictionFileManifestEntryResource {
    @JsonProperty("id")
    private String id = null;

    @JsonProperty("sourceBiller")
    private BillerTypeResource sourceBiller;

    @JsonProperty("identifier")
    private String identifier;

    @JsonProperty("contentFilenamePattern")
    private String contentFilenamePattern;

    @JsonProperty("markerFilenamePattern")
    private String markerFilenamePattern;

    @JsonProperty("daysOfWeek")
    private String daysOfWeek;

    @JsonProperty("receiptWindowStart")
    private OffsetTime receiptWindowStart;

    @JsonProperty("receiptWindowEnd")
    private OffsetTime receiptWindowEnd;

    @JsonProperty("lookbackDays")
    private Integer lookbackDays;

    @JsonProperty("missingFileDetection")
    private boolean missingFileDetection;

    @JsonProperty("sftpProfile")
    private RestrictionSFTPProfileResource sftpProfile;
}
