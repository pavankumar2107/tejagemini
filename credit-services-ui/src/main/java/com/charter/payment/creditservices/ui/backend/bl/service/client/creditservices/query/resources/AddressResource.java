package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import lombok.Data;

@Data
public class AddressResource {
  private String address1;
  private String address2;
  private String aptSuite;
  private String city;
  private String state;
  private String zip;

    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
