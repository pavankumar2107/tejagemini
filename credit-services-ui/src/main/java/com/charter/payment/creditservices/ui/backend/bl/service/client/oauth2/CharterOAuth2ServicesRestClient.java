package com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2;

import com.charter.payment.bl.common.rest.PaymentRestErrorHelper;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.OAuth2AccessToken;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.logging.StringToResource;
import com.charter.payment.creditservices.ui.backend.bl.rest.errorhandler.CreditServicesRestErrorHelper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.RefundAttemptResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.resource.OAuth2AccessTokenResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.mapper.CharterOAuth2ServicesMapper;
import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.resource.OAuth2UserResource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Slf4j
@Component
public class CharterOAuth2ServicesRestClient implements CharterOAuth2Services {
    private final String resourceName = "credit-services-oauth2";
    private static final String REGISTRATION_ID = "charter";

    private final String oauth2AuthorizationGrantType;
    private final String oauth2ClientId;
    private final String oauth2ClientSecret;
    private final String oauth2RedirectUri;
    private final String oauth2TokenUri;
    private final String oauth2UserInfoUri;
    private final WebClient client;
    private final CharterOAuth2ServicesMapper mapper;

    @Autowired
    public CharterOAuth2ServicesRestClient(ClientRegistrationRepository clientProperties, WebClient.Builder webClientBuilder, CharterOAuth2ServicesMapper mapper)
    {
        ClientRegistration clientRegistration = clientProperties.findByRegistrationId(REGISTRATION_ID);
        this.oauth2AuthorizationGrantType = clientRegistration.getAuthorizationGrantType().getValue();
        this.oauth2ClientId = clientRegistration.getClientId();
        this.oauth2ClientSecret = clientRegistration.getClientSecret();
        this.oauth2RedirectUri = clientRegistration.getRedirectUri();

        ClientRegistration.ProviderDetails providerDetails = clientRegistration.getProviderDetails();
        this.oauth2TokenUri = providerDetails.getTokenUri();
        this.oauth2UserInfoUri = providerDetails.getUserInfoEndpoint().getUri();

        this.mapper = mapper;

        this.client = webClientBuilder.build();
    }

    @Override
    public OAuth2AccessToken acquireToken(String code, String state) {
        //curl --request POST \--url https://<idphost:port> /nidp/oauth/nam/token
        // \--header 'content-type: application/x-www-form-urlencoded'
        // \--data '
        //      grant_type=authorization_code
        //      &client_id=b017c96c-b16a-4d80-a5fa-68f5050abc58
        //      &client_secret=ZDDwbuuWPdV_e5quAf7f0Jkg_iJJ7g
        //      &redirect_uri=https://client.oauth.com/callback
        //      &code=eyJhbGciOiJBMTI4S1ciLCJlbmMiOiJBMTI4R0NNIiwi.......
        //      &state=....'

        // this.oauth2AuthorizationGrantType
        // this.oauth2ClientId
        // this.oauth2ClientSecret
        // this.oauth2RedirectUri
        // code from @RequestParam
        // state from @RequestParam

        MultiValueMap<String, String> tokenRequestBody = new LinkedMultiValueMap<>();
        tokenRequestBody.add("grant_type", this.oauth2AuthorizationGrantType);
        tokenRequestBody.add("client_id", this.oauth2ClientId);
        tokenRequestBody.add("client_secret", this.oauth2ClientSecret);
        tokenRequestBody.add("redirect_uri", this.oauth2RedirectUri);
        tokenRequestBody.add("code", code);
        tokenRequestBody.add("state", state);

        ClientResponse response = client.post()
                .uri(this.oauth2TokenUri)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(tokenRequestBody))
                .exchange()
                .block();

        log.info("[Charter OAuth2 Services Rest Client] [acquireToken] (POST): {} ({})", response.toEntity(String.class), response.statusCode());

        OAuth2AccessTokenResource tokenResult = response
                .bodyToMono(OAuth2AccessTokenResource.class)
                .block();

        return mapper.mapOAuth2TokenResourceToDomain(tokenResult);
    }

    @Override
    public User getUserInfo(OAuth2AccessToken token) {
        ClientResponse response = client.get()
            .uri(this.oauth2UserInfoUri)
            .headers(httpHeaders -> {
                httpHeaders.add("Authorization", "Bearer " + token.getToken());
            })
            .exchange()
            .block();

        if (response != null) {
            log.info("\n[Charter OAuth2 Services Rest Client] [getUserInfo] (Status Code): {}", response.statusCode());
            String rawResponse = response.bodyToMono(String.class).block();
            //log.info("\n[Charter OAuth2 Services Rest Client] [getUserInfo] (Raw Response): {}", rawResponse);

            if (response.statusCode().is2xxSuccessful()) {
                OAuth2UserResource resource = StringToResource.convert(rawResponse, OAuth2UserResource.class);

                //log.info("\n[Charter OAuth2 Services Rest Client] [getUserInfo] (Response): {}", resource != null ? resource : "(null)");

                User user = mapper.mapOAuth2UserResourceToDomain(resource);
                log.info("\n[Charter OAuth2 Services Rest Client] [getUserInfo] (User Authenticated): {} - {}", user.getPNumber(), user.getCombinedName());

                return user;
            } else {
                throw CreditServicesRestErrorHelper.handleResponseException(response.statusCode(), rawResponse, resourceName);
            }
        } else {
            log.error("\n[Charter OAuth2 Services Rest Client] [getUserInfo] (ERROR): Response was null");
            return null;
        }
    }
}
