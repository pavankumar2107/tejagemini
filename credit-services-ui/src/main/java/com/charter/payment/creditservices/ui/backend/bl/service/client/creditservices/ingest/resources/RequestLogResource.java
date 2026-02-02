package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.api.model.BasicUserModel;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import java.time.*;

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
