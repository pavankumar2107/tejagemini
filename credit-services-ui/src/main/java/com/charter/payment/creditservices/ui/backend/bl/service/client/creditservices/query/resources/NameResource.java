package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * Provides a full representation of a user or customer&#x27;s name.
 */

@Data
public class NameResource {
  private String forename;
  private String middleName;
  private String surname;
  private String combinedName;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
