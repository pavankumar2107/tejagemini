package com.charter.payment.creditservices.ui.backend.bl.service.client.spm.resources;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Read-Only. Note: The invalidReasonCode and invalidReasonDesc fields are matched pairs, e.g. 001 &#x3D;&#x3D; \&quot;Data Update Required\&quot;
 */

@Validated
public class InvalidReasonResource {
    @JsonProperty("invalidDate")
    private LocalDate invalidDate = null;
    @JsonProperty("invalidReasonDesc")
    private InvalidReasonDescriptionResource invalidReasonDescription = null;
    @JsonProperty("invalidReasonScenario")
    private InvalidReasonScenarioResource invalidReasonScenario = null;

    public InvalidReasonResource invalidDate(LocalDate invalidDate) {
        this.invalidDate = invalidDate;
        return this;
    }

    /**
     * Get invalidDate
     *
     * @return invalidDate
     **/
    @Valid
    public LocalDate getInvalidDate() {
        return invalidDate;
    }

    public void setInvalidDate(LocalDate invalidDate) {
        this.invalidDate = invalidDate;
    }

    /**
     * Get invalidReasonDesc
     *
     * @return invalidReasonDesc
     **/
    public InvalidReasonDescriptionResource getInvalidReasonDescription() {
        return invalidReasonDescription;
    }

    public void setInvalidReasonDescription(InvalidReasonDescriptionResource invalidReasonDescription) {
        this.invalidReasonDescription = invalidReasonDescription;
    }

    public InvalidReasonScenarioResource getInvalidReasonScenario() {
        return invalidReasonScenario;
    }

    public void setInvalidReasonScenario(InvalidReasonScenarioResource invalidReasonScenario) {
        this.invalidReasonScenario = invalidReasonScenario;
    }

    @Override
    public int hashCode() {
        return Objects.hash(invalidDate, invalidReasonDescription, invalidReasonScenario);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        InvalidReasonResource invalidReason = (InvalidReasonResource) o;
        return Objects.equals(this.invalidDate, invalidReason.invalidDate) &&
                Objects.equals(this.invalidReasonDescription, invalidReason.invalidReasonDescription) &&
                Objects.equals(this.invalidReasonScenario, invalidReason.invalidReasonScenario);
    }

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
