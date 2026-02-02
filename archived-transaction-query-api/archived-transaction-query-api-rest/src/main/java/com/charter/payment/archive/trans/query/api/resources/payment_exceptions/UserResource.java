package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

/**
 * Basic representation of a user by name and ID.
 */

@Data
@ToString
public class UserResource {
  private NameResource name;
  private String userId;
  private String emailAddress;
}
