package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import lombok.Data;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * ReturnReasonCodeSetResource
 */
@Data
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
