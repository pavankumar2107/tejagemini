package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

/**
 * CardPaymentMethodExpDate
 */

@Data
public class CardPaymentMethodExpDateResource {
  private Integer year;
  private MonthResource month;
  private Integer monthValue;
  private Boolean leapYear;
    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
