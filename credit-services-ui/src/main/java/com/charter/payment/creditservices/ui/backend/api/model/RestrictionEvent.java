package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Data;

import java.time.Instant;

@Data
public class RestrictionEvent {
    private Instant timestamp = null;
    private String action = null;
    private String note = null;
    private BasicUserModel user = null;
}
