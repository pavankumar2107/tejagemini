package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.Role;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * UserResource
 */
@Data
@JsonAutoDetect(fieldVisibility = Visibility.ANY, getterVisibility = Visibility.NONE, setterVisibility = Visibility.NONE)
public class UserModel {
    @JsonProperty("ID")
    private String pNumber;

    public NamePartsModel name;

    @JsonProperty("email_address")
    private String emailAddress;

    @JsonProperty("roles")
    private List<String> roles;

    @JsonProperty("permissions")
    private List<String> permissions;

    @JsonProperty("availableOrganizations")
    private List<String> availableOrganizations;

    @JsonProperty("selectedOrganization")
    private String selectedOrganization;

    @JsonProperty("canApproveOwnRefund")
    private boolean canApproveOwnRefund;

    @Override
    public String toString() {
        return ObjectFormatter.formatToJson(this);
    }
}
