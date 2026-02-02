package com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.resource;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class OAuth2UserResource {
    @JsonProperty("sub")
    private String oauthUID;

    @JsonProperty("sAMAccountName")
    private String pNumber;

    @JsonProperty("name")
    private String name;

    @JsonProperty("given_name")
    private String givenName;

    @JsonProperty("family_name")
    private String familyName;

    @JsonProperty("email")
    private String email;

    @JsonProperty("department")
    private String department;

    @JsonProperty("title")
    private String title;

    @JsonProperty("memberof")
    private List<String> memberOf;

    private List<RoleResource> roles;

    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }

    @JsonCreator
    @SuppressWarnings("unchecked")
    public OAuth2UserResource(@JsonProperty("title") Object title) {
        if (title instanceof ArrayList) {
            this.roles = (List<RoleResource>) title;
        } else {
            this.title = (String) title;
            this.roles = new ArrayList<>();
            this.roles.add(RoleResource.fromValue((String) title));
        }
    }
}
