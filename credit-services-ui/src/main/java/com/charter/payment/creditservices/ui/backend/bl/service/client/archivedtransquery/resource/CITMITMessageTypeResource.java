package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;

/**
 * Gets or Sets CITMITMessageType
 */
public enum CITMITMessageTypeResource {
    CIT_SPM("CIT_SPM"),
    CIT_FDP("CIT_FDP"),
    CIT_REC("CIT_REC"),
    CIT_UNSCHED("CIT_UNSCHED"),
    CIT_GEN("CIT_GEN"),
    MIT_REC("MIT_REC"),
    MIT_UNSCHED("MIT_UNSCHED"),
    MIT_RAUTH("MIT_RAUTH");

  private String value;

  CITMITMessageTypeResource(String value) {
    this.value = value;
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
  public static CITMITMessageTypeResource fromValue(String text) {
    for (CITMITMessageTypeResource b : CITMITMessageTypeResource.values()) {
      if (String.valueOf(b.value).equals(text)) {
        return b;
      }
    }
    return null;
  }
}
