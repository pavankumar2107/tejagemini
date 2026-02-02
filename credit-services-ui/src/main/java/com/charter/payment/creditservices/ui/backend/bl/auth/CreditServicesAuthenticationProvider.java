package com.charter.payment.creditservices.ui.backend.bl.auth;

import com.charter.payment.creditservices.ui.backend.bl.auth.sso.OAuth2AuthenticationToken;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

public class CreditServicesAuthenticationProvider implements AuthenticationProvider {
    // TODO: Javadoc (why are we doing this?)
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        if (!(authentication instanceof OAuth2AuthenticationToken)) return null;

        OAuth2AuthenticationToken authenticationToken = (OAuth2AuthenticationToken) authentication;
        User user = authenticationToken.getPrincipal();

        String authenticatedHash = AES.decrypt(authenticationToken.getCredentials());
        String encryptedAuthHash = CreditServicesAuthenticationHandler.getHashBasis(user, authenticationToken.getAccessToken().getToken());
        if (encryptedAuthHash.equals(authenticatedHash)) {
            return authentication;
        } else {
            throw new BadCredentialsException("Authentication failed due to hash mismatch.");
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(OAuth2AuthenticationToken.class);
    }
}
