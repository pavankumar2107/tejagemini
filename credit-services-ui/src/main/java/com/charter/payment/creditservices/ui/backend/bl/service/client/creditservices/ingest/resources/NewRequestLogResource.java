package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.*;
/**
 * Represents a log to be added to a refund.
 */

@Data
@EqualsAndHashCode(callSuper = true)
public class NewRequestLogResource extends RequestLogResource {
  private String refundRequestId;

  @Override
  public String toString() { return ObjectFormatter.formatToJson(this); }
}
