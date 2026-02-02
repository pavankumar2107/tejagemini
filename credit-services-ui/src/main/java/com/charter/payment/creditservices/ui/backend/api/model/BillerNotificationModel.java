package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.BillerNotificationStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.BillerNotificationType;
import lombok.Data;

import java.time.Instant;

@Data
public class BillerNotificationModel {
    private BillerNotificationType notificationType;
    private BillerNotificationStatus billerNotificationStatus = BillerNotificationStatus.PENDING;
    private Instant createdTimestamp;
    private Instant sentTimestamp;
    private Instant acknowledgedTimestamp;
    private String correlationId;
}