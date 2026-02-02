package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

import java.time.Instant;

/**
 * Represents a log that can be added to refunds for a complete history.
 */

@Data
public class RequestLogResource {
  private String requestLogId;
  private Instant timestamp;
  private UserResource user;
  private RequestLogTypeResource type;
  private String note;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}