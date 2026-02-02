package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

import java.time.OffsetDateTime;

/**
 * BillerNotificationResource
 */

@Data
@ToString
public class BillerNotificationResource {
    private BillerNotificationTypeResource notificationType;
    private BillerNotificationStatusResource billerNotificationStatus;
    private OffsetDateTime createdTimestamp;
    private OffsetDateTime sentTimestamp;
    private OffsetDateTime acknowledgedTimestamp;
    private String correlationId;
}