package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import java.time.OffsetDateTime;

/**
 * BillerNotificationResource
 */

@Data
public class BillerNotificationResource {
    private BillerNotificationTypeResource notificationType;
    private BillerNotificationStatusResource billerNotificationStatus;
    private OffsetDateTime createdTimestamp;
    private OffsetDateTime sentTimestamp;
    private OffsetDateTime acknowledgedTimestamp;
    private String correlationId;

    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}