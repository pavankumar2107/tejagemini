package com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.resource;

import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.springframework.util.ObjectUtils.isEmpty;

public enum RoleResource {
    AGENT(
            "Credit Services Associate",
            "Credit Services Specialist",
            "Credit Services Analyst",
            "Credit Services Associate",
            "Credit Services Specialist",
            "Credit Srvcs Prof - Prior Debt",
            "Credit Srvcs Prof - Recovery"
    ),
    SUPERVISOR(
            "Sr Credit Services Specialist",
            "Sup, Credit Services",
            "Sup, Credit Services",
            "Mgr, Credit Services-Ops",
            "Sr Mgr, Credit Services-Ops",
            "Sr Dir, Credit Services-Ops"
    ),
    ADMIN(
            //"CN=RG-CP-ProductMgmt-Contractors,OU=Product,OU=Corporate,OU=Roles,OU=Groups,OU=SPECTRUM,DC=CORP,DC=CHARTERCOM,DC=com"
    );

    public boolean containTitle(String title) {
        return titleLists.contains(title);
    }

    public static RoleResource getRoleForTitle(String title) {
        return Arrays.stream(values())
                .filter(r -> r.containTitle(title))
                .findFirst()
                .orElse(null);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static RoleResource fromValue(String text) {
        return getRoleForTitle(text);
    }

    private List<String> titleLists;

    RoleResource(String... titleLists) {
        this.titleLists = isEmpty(titleLists) ? new ArrayList<>() : Arrays.asList(titleLists);
    }

    @Override
    public String toString() { return ObjectFormatter.formatToJson(this); }
}
