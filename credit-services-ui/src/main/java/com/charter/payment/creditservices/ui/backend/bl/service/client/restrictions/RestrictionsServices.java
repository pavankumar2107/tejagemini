package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions;

import com.charter.payment.creditservices.ui.backend.api.model.*;

import java.util.List;

/**
 * CreditsQueryServices
 */
public interface RestrictionsServices {
    // get restrictions
    RestrictionModel getRestriction(String restrictionId);
    APIResponseContainerModel<SearchReturnModel<RestrictionModel>> retrieveRestrictions(RestrictionSearchParamsModel searchParams);
    RestrictionModel createRestriction(RestrictionRequestModel restrictionRequest);
    RestrictionModel updateRestriction(String restrictionId, RestrictionRequestModel restrictionRequest);
}
