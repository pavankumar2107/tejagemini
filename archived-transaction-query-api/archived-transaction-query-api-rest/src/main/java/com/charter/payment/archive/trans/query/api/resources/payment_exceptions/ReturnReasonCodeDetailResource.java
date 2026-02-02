package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import lombok.Data;
import lombok.ToString;

/**
 * ReturnReasonCodeDetailResource
 */
@Data
@ToString
public class ReturnReasonCodeDetailResource {
    private String code;

    private String value;

    private String detail;

    private boolean shouldInvalidate;

    private boolean shouldBlacklist;
}
