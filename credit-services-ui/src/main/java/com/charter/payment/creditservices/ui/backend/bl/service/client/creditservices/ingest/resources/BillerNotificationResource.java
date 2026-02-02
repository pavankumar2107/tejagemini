package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.time.*;
/**
 * BillerNotificationResource
 */

@Data
public class BillerNotificationResource {
  private BillerNotificationTypeResource notificationType;
  private BillerNotificationStatusResource billerNotificationStatus;
  private Instant createdTimestamp;
  private Instant sentTimestamp;
  private Instant acknowledgedTimestamp;

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}
