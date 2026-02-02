package com.charter.payment.creditservices.ui.backend.api.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.util.Assert;

@TestConfiguration
@Primary
public class CustomClientRegistrationRepositoryTestConfig implements ClientRegistrationRepository {

    public CustomClientRegistrationRepositoryTestConfig() {
    }

    @Override
    public ClientRegistration findByRegistrationId(String registrationId) {
        Assert.hasText(registrationId, "registrationId cannot be empty");

        return ClientRegistration.withRegistrationId(registrationId)
                .clientId("ec96dd82-fe90-44ef-9e57-b352198f39d2")
                .clientSecret(("BiOe__vgsJi07gAyYvV4IB6wJe84Kq8fmMdhHtcHrEYnNEHmjg-TU1OowZYATl2yjfKqcvKbcO1BpQ97Qdkv1g"))
                .authorizationGrantType(new AuthorizationGrantType(("authorization_code")))
                .redirectUri(("https://dev-credit-services.charter.com/api/auth/oauth2/callback"))

                .scope("profile","email","CompanyWidePaymentServices")
                .authorizationUri(("https://login.esso-uat.charter.com:8443/nidp/oauth/nam/authz"))
                .tokenUri(("https://login.esso-uat.charter.com:8443/nidp/oauth/nam/token"))
                .userInfoUri(("https://login.esso-uat.charter.com:8443/nidp/oauth/nam/userinfo"))
                .build();
    }
}