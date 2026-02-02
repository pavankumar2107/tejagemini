package com.charter.payment.archive.trans.query.api.resources.payment_exceptions;

import com.charter.payment.archive.trans.query.api.resources.transactions.logging.ObjectFormatter;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class AddressResource {
  private String address1;
  private String address2;
  private String aptSuite;
  private String city;
  private String state;
  private String zip;
}
