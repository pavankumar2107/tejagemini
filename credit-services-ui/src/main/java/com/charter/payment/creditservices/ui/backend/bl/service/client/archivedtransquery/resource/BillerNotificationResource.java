package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.Instant;
import java.util.Objects;

/**
 * BillerNotification
 */
@Validated
public class BillerNotificationResource {
  @JsonProperty("notificationType")
  private BillerNotificationTypeResource notificationType = null;

  @JsonProperty("billerNotificationStatus")
  private BillerNotificationStatusResource billerNotificationStatus = null;

  @JsonProperty("createdTimestamp")
  private Instant createdTimestamp;

  @JsonProperty("sentTimestamp")
  private Instant sentTimestamp = null;

  @JsonProperty("acknowledgedTimestamp")
  private Instant acknowledgedTimestamp = null;

  public BillerNotificationResource notificationType(BillerNotificationTypeResource notificationType) {
    this.notificationType = notificationType;
    return this;
  }

  /**
   * Get notificationType
   * @return notificationType
  **/

  @Valid
  public BillerNotificationTypeResource getNotificationType() {
    return notificationType;
  }

  public void setNotificationType(BillerNotificationTypeResource notificationType) {
    this.notificationType = notificationType;
  }

  public BillerNotificationResource notificationStatus(BillerNotificationStatusResource notificationStatus) {
    this.billerNotificationStatus = notificationStatus;
    return this;
  }

  public BillerNotificationResource createdTimestamp(Instant createdTimestamp) {
    this.createdTimestamp = createdTimestamp;
    return this;
  }

  /**
   * Get createdTimestamp
   * @return createdTimestamp
   **/

  @Valid
  public Instant getCreatedTimestamp() {
    return createdTimestamp;
  }

  public void setCreatedTimestamp(Instant createdTimestamp) {
    this.createdTimestamp = createdTimestamp;
  }

  /**
   * Get billerNotificationStatus
   * @return billerNotificationStatus
  **/

  @Valid
  public BillerNotificationStatusResource getBillerNotificationStatus() {
    return billerNotificationStatus;
  }

  public void setBillerNotificationStatus(BillerNotificationStatusResource billerNotificationStatus) {
    this.billerNotificationStatus = billerNotificationStatus;
  }

  public BillerNotificationResource sentTimestamp(Instant sentTimestamp) {
    this.sentTimestamp = sentTimestamp;
    return this;
  }

  /**
   * Get sentTimestamp
   * @return sentTimestamp
  **/

  @Valid
  public Instant getSentTimestamp() {
    return sentTimestamp;
  }

  public void setSentTimestamp(Instant sentTimestamp) {
    this.sentTimestamp = sentTimestamp;
  }

  public BillerNotificationResource ackTimestamp(Instant ackTimestamp) {
    this.acknowledgedTimestamp = ackTimestamp;
    return this;
  }

  /**
   * Get acknowledgedTimestamp
   * @return acknowledgedTimestamp
  **/

  @Valid
  public Instant getAcknowledgedTimestamp() {
    return acknowledgedTimestamp;
  }

  public void setAcknowledgedTimestamp(Instant acknowledgedTimestamp) {
    this.acknowledgedTimestamp = acknowledgedTimestamp;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    BillerNotificationResource billerNotification = (BillerNotificationResource) o;
    return Objects.equals(this.notificationType, billerNotification.notificationType) &&
        Objects.equals(this.billerNotificationStatus, billerNotification.billerNotificationStatus) &&
        Objects.equals(this.sentTimestamp, billerNotification.sentTimestamp) &&
        Objects.equals(this.acknowledgedTimestamp, billerNotification.acknowledgedTimestamp);
  }

  @Override
  public int hashCode() {
    return Objects.hash(notificationType, billerNotificationStatus, sentTimestamp, acknowledgedTimestamp);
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
