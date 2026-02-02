package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

/**
 * Provides a full representation of a user or customer&#x27;s name.
 */

@Data
@Builder
@ToString
@AllArgsConstructor
public class NameResource {
  private String forename;
  private String middleName;
  private String surname;
  private String combinedName;
}
