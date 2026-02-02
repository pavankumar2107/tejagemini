package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

/**
 * CardPaymentMethodExpDate
 */

@Data
@ToString
public class CardPaymentMethodExpDateResource {
  private Integer year;
  private MonthResource month;
  private Integer monthValue;
  private Boolean leapYear;
}
