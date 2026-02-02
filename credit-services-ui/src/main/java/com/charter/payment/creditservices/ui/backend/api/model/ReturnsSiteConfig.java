package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Builder
@Data
public class ReturnsSiteConfig {
    public static final String PORTAL_NAME = "returns";
    private Map<String, EFTReturnReasonCodeModel> returnReasons;
    private boolean enabled;
    private int maxCommentLength;
}
