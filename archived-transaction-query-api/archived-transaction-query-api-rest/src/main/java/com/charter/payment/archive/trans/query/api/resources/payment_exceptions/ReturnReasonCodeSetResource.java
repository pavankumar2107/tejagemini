package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import lombok.Data;
import lombok.ToString;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * ReturnReasonCodeSetResource
 */
@Data
@ToString
public class ReturnReasonCodeSetResource {
    private Instant updatedAt;

    private String updatedBy;

    private String updateDetails;

    private Map<String, ReturnReasonCodeDetailResource> reasonCodes = new HashMap<>();

    public void addReason(ReturnReasonCodeDetailResource reason) {
        if (reason == null || isEmpty(reason.getCode())) {
            return;
        }

        // Add code to the map
        this.reasonCodes.put(reason.getCode(), reason);
    }
}
