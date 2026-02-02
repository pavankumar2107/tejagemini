package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * CreditCardFraudDetectionData
 */
@Validated
public class CreditCardFraudDetectionDataResource {
  @JsonProperty("sessionId")
  private String sessionId = null;

  @JsonProperty("cidPhoneNum")
  private String cidPhoneNum = null;

  @JsonProperty("emailAddr")
  private String emailAddr = null;

  public CreditCardFraudDetectionDataResource sessionId(String sessionId) {
    this.sessionId = sessionId;
    return this;
  }

  /**
   * Get sessionId
   * @return sessionId
  **/

  public String getSessionId() {
    return sessionId;
  }

  public void setSessionId(String sessionId) {
    this.sessionId = sessionId;
  }

  public CreditCardFraudDetectionDataResource cidPhoneNum(String cidPhoneNum) {
    this.cidPhoneNum = cidPhoneNum;
    return this;
  }

  /**
   * Get cidPhoneNum
   * @return cidPhoneNum
  **/

  public String getCidPhoneNum() {
    return cidPhoneNum;
  }

  public void setCidPhoneNum(String cidPhoneNum) {
    this.cidPhoneNum = cidPhoneNum;
  }

  public CreditCardFraudDetectionDataResource emailAddress(String emailAddress) {
    this.emailAddr = emailAddress;
    return this;
  }

  /**
   * Get emailAddr
   * @return emailAddr
  **/

  public String getEmailAddr() {
    return emailAddr;
  }

  public void setEmailAddr(String emailAddr) {
    this.emailAddr = emailAddr;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CreditCardFraudDetectionDataResource creditCardFraudDetectionData = (CreditCardFraudDetectionDataResource) o;
    return Objects.equals(this.sessionId, creditCardFraudDetectionData.sessionId) &&
        Objects.equals(this.cidPhoneNum, creditCardFraudDetectionData.cidPhoneNum) &&
        Objects.equals(this.emailAddr, creditCardFraudDetectionData.emailAddr);
  }

  @Override
  public int hashCode() {
    return Objects.hash(sessionId, cidPhoneNum, emailAddr);
  }

  @Override
  public String toString() {
    return ObjectFormatter.formatToJson(this);
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}
