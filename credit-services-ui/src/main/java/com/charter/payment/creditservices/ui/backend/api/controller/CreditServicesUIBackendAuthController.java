package com.charter.payment.creditservices.ui.backend.api.controller;

import com.charter.payment.creditservices.ui.backend.api.model.ActiveDirectoryDlListModel;
import com.charter.payment.creditservices.ui.backend.api.model.AuthenticationResponseModel;
import com.charter.payment.creditservices.ui.backend.api.model.UserModel;
import com.charter.payment.creditservices.ui.backend.api.model.constants.AuthenticationResult;
import com.charter.payment.creditservices.ui.backend.api.model.mapper.CreditServicesUIBackendAPIMapper;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import com.charter.payment.creditservices.ui.backend.config.OrganizationConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URL;
import java.util.List;
import java.util.Set;

@RestController// TODO: Better endpoint (e.g. "/credit-services/v1/")
@RequestMapping("/api")
public class CreditServicesUIBackendAuthController {
    private final CreditServicesAuthenticationHandler authHandler;
    private final RequestCache requestCache;
    private final CreditServicesUIBackendAPIMapper mapper;
    private final String creditServicesBackendBaseRedirectUri;
    private final Boolean isLowerEnv;
    private final OrganizationConfiguration organizationConfiguration;

    @Autowired // Use constructor injection - it's the way of the future
    public CreditServicesUIBackendAuthController(
            CreditServicesAuthenticationHandler authHandler,
            RequestCache requestCache,
            CreditServicesUIBackendAPIMapper mapper,
            CreditServicesUIBackendProperties creditServicesUIBackendProperties,
            OrganizationConfiguration organizationConfiguration
    ) {
        this.authHandler = authHandler;
        this.requestCache = requestCache;
        this.mapper = mapper;
        this.creditServicesBackendBaseRedirectUri = creditServicesUIBackendProperties.getCreditServicesBackendBaseRedirectUri();
        this.isLowerEnv = creditServicesUIBackendProperties.getIsLowerEnv();
        this.organizationConfiguration = organizationConfiguration;
    }

    @GetMapping("/agents/user_info")
    public UserModel agents() throws Exception {
        try {
            User user = authHandler.getCurrentUser();
            return mapper.mapUserDomainToResource(user);
        } catch (Exception e) {
            // TODO: handle mapping exception
            throw e;
        }
    }

    @GetMapping("/tests/headers")
    public String test_headers(
            @RequestHeader HttpHeaders headers
    ) throws Exception {
        StringBuilder result = new StringBuilder();

        Set<String> keys = headers.keySet();

        for (String key : keys) {
            result.append(key).append(" -> ").append(headers.get(key)).append("<br>");
        }

        return result.toString();
    }

    /**
     * Handle the OAuth2 callback on login
     * @param request
     * @param response
     * @param code -- authorization code is ...
     * @param state
     * @return
     * @throws Exception
     */
    @GetMapping(value = { "/auth/oauth2/callback", "/oauth2/callback" })
    public AuthenticationResponseModel handleCallback(
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestParam("code") String code,
            @RequestParam("state") String state
    ) throws Exception
    {
        AuthenticationResult result = authHandler.handleCallback(request, code, state);
        if (result.isAuthenticated()) {
            SavedRequest savedRequest = requestCache.getRequest(request, response);
            if (savedRequest != null) {
                URL url = new URL(savedRequest.getRedirectUrl());
                String path = url.getPath();

                OrganizationConfiguration.OrgConfigs orgConfigs = organizationConfiguration.getOrganizationConfigurations(authHandler.getCurrentUser().getSelectedOrganization());

                for (String portal : orgConfigs.getPortals()) {
                    if (path.matches("^" + this.creditServicesBackendBaseRedirectUri + "/" + portal)) {
                        response.setHeader("Location", this.creditServicesBackendBaseRedirectUri + url.getPath());
                        response.setStatus(302);
                        // we cannot return any data if there is a success, because it messes with our 302 Header
                        return null;
                    }
                }
            }

            response.setHeader("Location", this.creditServicesBackendBaseRedirectUri + "/");
            response.setStatus(302);
            // we cannot return any data if there is a success, because it messes with our 302 Header
            return null;
        } else {
            response.setContentType("text/plain");
            response.setCharacterEncoding("UTF-8");
            return new AuthenticationResponseModel("Authentication Failed.", result);
        }
    }

    @PostMapping("/agents/user_info_update")
    public UserModel updateUserInfo(@RequestBody String dl) throws Exception{
        User user;
        try{
            if(isLowerEnv) {
                user = authHandler.updateCurrentUser(dl);
            }else {
                user = authHandler.getCurrentUser();
            }
        }catch (Exception e){
            throw e;
        }

        return mapper.mapUserDomainToResource(user);
    }

    @PostMapping("/agents/switch_organization")
    public UserModel switchUserOrganization(@RequestBody String organization) {
        User user = authHandler.switchUserOrganization(organization);

        return mapper.mapUserDomainToResource(user);
    }

    @GetMapping("/fetch/active_directory_dl_list")
    public ActiveDirectoryDlListModel ActiveDirectoryDlEntryList() throws  Exception{
        try {
            if(isLowerEnv)
                return new ActiveDirectoryDlListModel(authHandler.getActiveDirectoryDlEntry());
            else
                return null;
        }catch (Exception e){
            throw  e;
        }
    }
}
