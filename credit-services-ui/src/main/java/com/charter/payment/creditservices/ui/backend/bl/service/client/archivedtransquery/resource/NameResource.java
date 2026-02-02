package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import java.util.Objects;

/**
 * Name
 */
@Validated
public class NameResource {
  @JsonProperty("first")
  private String first = null;

  @JsonProperty("middle")
  private String middle = null;

  @JsonProperty("last")
  private String last = null;

  public NameResource first(String first) {
    this.first = first;
    return this;
  }

  /**
   * Get first
   * @return first
  **/

  public String getFirst() {
    return first;
  }

  public void setFirst(String first) {
    this.first = first;
  }

  public NameResource middle(String middle) {
    this.middle = middle;
    return this;
  }

  /**
   * Get middle
   * @return middle
  **/

  public String getMiddle() {
    return middle;
  }

  public void setMiddle(String middle) {
    this.middle = middle;
  }

  public NameResource last(String last) {
    this.last = last;
    return this;
  }

  /**
   * Get last
   * @return last
  **/

  public String getLast() {
    return last;
  }

  public void setLast(String last) {
    this.last = last;
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    NameResource name = (NameResource) o;
    return Objects.equals(this.first, name.first) &&
        Objects.equals(this.middle, name.middle) &&
        Objects.equals(this.last, name.last);
  }

  @Override
  public int hashCode() {
    return Objects.hash(first, middle, last);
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
