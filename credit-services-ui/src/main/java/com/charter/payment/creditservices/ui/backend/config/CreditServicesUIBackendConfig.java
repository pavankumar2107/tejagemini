package com.charter.payment.creditservices.ui.backend.config;

import com.charter.payment.creditservices.ui.backend.CreditServicesUIBackendApplication;
import com.charter.payment.creditservices.ui.backend.bl.auth.AES;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationProvider;
import com.charter.payment.creditservices.ui.backend.bl.logging.ObjectFormatter;
import com.charter.payment.paymentmethods.blacklist.client.config.BlacklistedPaymentMethodClientConfig;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.reactive.ClientHttpConnector;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.ExpressionUrlAuthorizationConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import reactor.netty.http.client.HttpClient;

import javax.net.ssl.SSLException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;

@EnableAsync
@Configuration("ApplicationConfig")
@ComponentScan(basePackageClasses = {CreditServicesUIBackendApplication.class})
@Import(value={EmbeddedTomcatConfiguration.class, BlacklistedPaymentMethodClientConfig.class})
@EnableConfigurationProperties(CreditServicesUIBackendProperties.class)
public class CreditServicesUIBackendConfig implements WebMvcConfigurer {
    @Value("${credit-services-backend.portals}")
    private List<String> portals;
    private final List<String> oauth2Ciphers;
    private final String creditServicesBackendBaseUri;
    private final Boolean enableTestUser;

    private final CreditServicesUIBackendProperties properties;

    @Autowired
    public CreditServicesUIBackendConfig(CreditServicesUIBackendProperties properties) {
        AES.setKey(properties.getAuthEncryptionKey());
        this.oauth2Ciphers = properties.getOauth2SslCiphers();
        this.creditServicesBackendBaseUri = properties.getCreditServicesBackendBaseUri();
        this.enableTestUser = properties.getEnableTestUser();
        this.properties = properties;
    }

    @Bean
    public void SetObjectFormatterOptions(){
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        ObjectFormatter.setObjectMapper(mapper);
    }

    // TODO: Javadoc (why are we doing this?)
    @Bean
    public RequestCache requestCache() {
        return new HttpSessionRequestCache();
    }

    // TODO: Javadoc (why are we doing this?)
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry
                .addResourceHandler(this.creditServicesBackendBaseUri + "/**")
                .addResourceLocations("classpath:/frontend/");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedMethods("HEAD", "GET", "PUT", "POST", "DELETE", "PATCH");
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .requestCache()
                .requestCache(requestCache());

        if (!this.enableTestUser) {
            http
                    .authorizeHttpRequests(auth -> auth.requestMatchers("/api/auth/oauth2/callback", "/api/oauth2/callback").permitAll()
                    .anyRequest().authenticated()
            );

            http.oauth2Login();

            http.sessionManagement()
                    .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED);

            http.securityContext(securityContext -> securityContext.securityContextRepository(new HttpSessionSecurityContextRepository()));

            http
                    .cors();

            http
                    .exceptionHandling()
                    .defaultAuthenticationEntryPointFor(
                            new RejectUnauthorizedAuthenticationEntryPoint(),
                            new RegexRequestMatcher("^/api/((?!auth/oauth2/callback|oauth2/callback).*)", null)
                    )
                    .defaultAuthenticationEntryPointFor(
                            new RedirectUnauthorizedToAuth2LoginAuthenticationEntryPoint(properties),
                            new RegexRequestMatcher("^/((?!api/auth/oauth2/callback|api/oauth2/callback).*)", null)
                    );

            http
                    //.csrf().csrfTokenRepository(new CookieCsrfTokenRepository());
                    .csrf().disable();

            http
                    .logout()
                    .logoutUrl("/auth/logout")
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID");
        } else {
            http.csrf().disable();
        }

        return http.build();
    }

    @Bean
    AuthenticationManager authManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authenticationManagerBuilder =
                http.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.authenticationProvider(new CreditServicesAuthenticationProvider());
        return authenticationManagerBuilder.build();
    }

    // TODO: Javadoc (why are we doing this?)
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        String viewName = "forward:/index.html";

        // Add view name for root
        registry.addViewController("/").setViewName(viewName);

        // Add view name for each portal as configured in properties
        portals.forEach(portal -> registry.addViewController("/" + portal + "/*").setViewName(viewName));
        registry.addViewController("/auth/account").setViewName(viewName); // special case because /auth/logout interferes
    }

    @Component
    public static class RejectUnauthorizedAuthenticationEntryPoint extends BasicAuthenticationEntryPoint {
        @Override
        public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authEx) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }

        @Override
        public void afterPropertiesSet() {
            //super.afterPropertiesSet();
        }
    }

    // sigh, why is this even necessary... (spring oauth2 library sucks)
    @Component
    public static class RedirectUnauthorizedToAuth2LoginAuthenticationEntryPoint extends BasicAuthenticationEntryPoint {

        private final String oauth2AuthorizationRedirectUri;

        @Autowired
        public RedirectUnauthorizedToAuth2LoginAuthenticationEntryPoint(CreditServicesUIBackendProperties properties) {
            this.oauth2AuthorizationRedirectUri = properties.getOauth2AuthorizationRedirectUri();
        }

        @Override
        public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authEx) throws IOException {
            response.setStatus(HttpServletResponse.SC_FOUND);
            response.setHeader(HttpHeaders.LOCATION, this.oauth2AuthorizationRedirectUri);
            response.flushBuffer(); // right, okay, so, I believe this sends the output to the browser immediately (it continues work on the thread, but in theory the browser is already redirecting while the server continues to process)
            // is it possible to flush and stop execution?
            //throw new RuntimeException(); // this works absolutely fine, except it makes a mess of my beautiful logs
        }

        @Override
        public void afterPropertiesSet() {
            //super.afterPropertiesSet();
        }
    }

    @Bean
    public WebClient.Builder webClientBuilder() throws SSLException {
        SslContext sslContext = SslContextBuilder.forClient()
                .ciphers(oauth2Ciphers)
                .build();

        HttpClient httpClient = HttpClient.create().secure(sslContextSpec ->
                sslContextSpec.sslContext(sslContext)
        );

        ClientHttpConnector httpConnector = new ReactorClientHttpConnector(httpClient);
        return WebClient.builder().exchangeStrategies(ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(properties.getMaxWebClientBufferSize()))
                .build())
                .clientConnector(httpConnector);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        if (enableTestUser) {
            configuration.setAllowedOriginPatterns(Collections.singletonList("*"));
        } else {
            configuration.setAllowedOriginPatterns(Collections.singletonList("*.chartercom.com"));
        }

        configuration.setAllowedMethods(Collections.unmodifiableList(Arrays.asList("HEAD", "GET", "POST", "PUT", "DELETE", "PATCH")));
        configuration.setAllowCredentials(true);
        configuration.setAllowedHeaders(Collections.unmodifiableList(Arrays.asList("Authorization", "Cache-Control", "Content-Type")));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
