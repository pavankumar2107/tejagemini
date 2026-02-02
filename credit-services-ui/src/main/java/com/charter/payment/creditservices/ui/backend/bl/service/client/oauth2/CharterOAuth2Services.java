package com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2;

import com.charter.payment.creditservices.ui.backend.bl.auth.sso.OAuth2AccessToken;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;

public interface CharterOAuth2Services {
    OAuth2AccessToken acquireToken(String code, String state);
    User getUserInfo(OAuth2AccessToken token);
}
