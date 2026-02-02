package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Data;

/**
 * EFTReturnReasonCodeModel
 */
@Data
public class EFTReturnReasonCodeModel {
    private String name;

    private String detail;

    private String value;

    private boolean shouldInvalidate;

    private boolean shouldBlacklist;

    private boolean shouldWaiveFee;
}
