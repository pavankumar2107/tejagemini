package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * Basic representation of a user by name and ID.
 */

@Data
public class UserResource {
  private NameResource name;
  private String userId;
  private String emailAddress;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
