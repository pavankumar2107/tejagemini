package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import lombok.Data;

/**
 * ReturnReasonCodeDetailResource
 */
@Data
public class ReturnReasonCodeDetailResource {
    private String code;

    private String value;

    private String detail;

    private boolean shouldInvalidate;

    private boolean shouldBlacklist;

    private boolean shouldWaiveFee;
}
