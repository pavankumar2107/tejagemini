package com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.resource.AccountSearchResultResource;

import java.util.List;

/**
 * PaymentHelperServices
 */
public interface PaymentHelperServices {
    List<String> getActiveDivisionIds();
    List<String> getRestrictedDivisionIds();
    boolean checkAccountExists(CustomerIdentityModel customerIdentity);
    List<AccountModel> retrieveAccountInformation(CustomerIdentityModel customerIdentity);
}
