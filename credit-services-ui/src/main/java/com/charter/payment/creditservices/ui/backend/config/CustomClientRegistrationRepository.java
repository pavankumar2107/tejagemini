package com.charter.payment.creditservices.ui.backend.config;

import com.charter.payment.client.ServiceConfigPropertyHelperServicesImpl;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.Arrays;

@Component
@Slf4j
public class CustomClientRegistrationRepository implements ClientRegistrationRepository {

    @Autowired
    public CustomClientRegistrationRepository(ServiceConfigPropertyHelperServicesImpl configPropertyHelperServices) {
        this.configPropertyHelperServices = configPropertyHelperServices;
    }

    private final ServiceConfigPropertyHelperServicesImpl configPropertyHelperServices;
   private final String REGISTRATION_ID_KEY="oauth2.client.registration.charter.registrationId";
    private final String SCOPE_KEY=  "oauth2.client.registration.charter.scope";
    private final String CLIENT_ID_KEY="oauth2.client.registration.charter.clientId";
    private final String CLIENT_SECRET_KEY="oauth2.client.registration.charter.clientSecret";
    private final String AUTHORIZATION_GRANT_TYPE_KEY="oauth2.client.registration.charter.authorizationGrantType";
    private final String REDIRECT_URI_KEY= "oauth2.client.registration.charter.redirectUri";
    private final String USERINFO_URI_KEY="oauth2.client.provider.charter.userInfoUri";
    private final String AUTHORIZATION_URI_KEY ="oauth2.client.provider.charter.authorizationUri";

    private final String TOKEN_URI_KEY ="oauth2.client.provider.charter.tokenUri";

    @Override
    public ClientRegistration findByRegistrationId(String registrationId) {
        Assert.hasText(registrationId, "registrationId cannot be empty");

        return ClientRegistration.withRegistrationId(registrationId)
                .clientId(getPropertyValue(CLIENT_ID_KEY))
                .clientSecret(getPropertyValue(CLIENT_SECRET_KEY))
                .authorizationGrantType(new AuthorizationGrantType(getPropertyValue(AUTHORIZATION_GRANT_TYPE_KEY)))
                .redirectUri(getPropertyValue(REDIRECT_URI_KEY))
                .scope(Arrays.stream(getPropertyValue(SCOPE_KEY).split(","))
                        .map(String::trim)
                        .toArray(String[]::new))
                .authorizationUri(getPropertyValue(AUTHORIZATION_URI_KEY))
                .tokenUri(getPropertyValue(TOKEN_URI_KEY))
                .userInfoUri(getPropertyValue(USERINFO_URI_KEY))
                .build();

        }

    private String getPropertyValue(String key){
        String value= configPropertyHelperServices.getPropertyValueWithPropertyName(key);
        try {
            Assert.hasText(key, "Empty value from DB cache for the key: " + key);
        }catch (IllegalArgumentException ie){
            log.error("Error fetching property value from cache for key:{} " , key, ie);
            throw ie;
        }
        return value;
    }
}