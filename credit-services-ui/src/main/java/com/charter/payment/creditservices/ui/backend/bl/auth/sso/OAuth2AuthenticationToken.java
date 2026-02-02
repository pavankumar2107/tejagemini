package com.charter.payment.creditservices.ui.backend.bl.auth.sso;

import java.util.Collection;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

public class OAuth2AuthenticationToken extends AbstractAuthenticationToken {
    private static final long serialVersionUID = -1337L;
    private final User authenticatedUser;
    private final OAuth2AccessToken accessToken;

    public OAuth2AuthenticationToken(User user, OAuth2AccessToken accessToken, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.authenticatedUser = user;
        this.accessToken = accessToken;
        this.setAuthenticated(true);
    }

    @Override
    public String getCredentials() {
        return authenticatedUser.getAuthHash();
    }

    @Override
    public User getPrincipal() {
        return authenticatedUser;
    }

    @Override
    public String getName() {
        return authenticatedUser.getOAuthUID();
    }

    public OAuth2AccessToken getAccessToken() {
        return accessToken;
    }
}
