package com.charter.payment.creditservices.ui.backend.bl.auth.sso;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class OAuth2AccessToken {
    private String token;

    private String tokenType;

    private Long expiresIn;

    private String refreshToken;

    private String scope;
}
