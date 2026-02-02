package com.charter.payment.creditservices.ui.backend.api.config;

import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.CharterOAuth2ServicesRestClient;
import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.mapper.CharterOAuth2ServicesMapper;
import org.junit.jupiter.api.Order;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.reactive.function.client.WebClient;

@TestConfiguration
@Order(1)
public class TestSecurityConfig {

    @Bean
    public SecurityFilterChain testFilterChain(HttpSecurity http) throws Exception {
        http.csrf().disable()
                .authorizeHttpRequests().anyRequest().permitAll();
        return http.build();
    }
}
