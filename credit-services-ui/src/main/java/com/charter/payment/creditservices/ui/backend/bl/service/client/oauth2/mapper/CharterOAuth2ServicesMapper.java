package com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.mapper;

import com.charter.payment.creditservices.ui.backend.bl.auth.sso.OAuth2AccessToken;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.Role;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.resource.OAuth2AccessTokenResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.resource.OAuth2UserResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.oauth2.resource.RoleResource;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;


@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface CharterOAuth2ServicesMapper {
    OAuth2AccessToken mapOAuth2TokenResourceToDomain(OAuth2AccessTokenResource resource);

    @Mappings({
            @Mapping(target = "OAuthUID", source = "oauthUID"),
            @Mapping(target = "combinedName", source = "name"),
            @Mapping(target = "firstName", source = "givenName"),
            @Mapping(target = "lastName", source = "familyName"),
            @Mapping(target = "emailAddress", source = "email"),
            @Mapping(target = "memberOf", source = "memberOf"),
            @Mapping(target = "authHash", ignore = true),
            @Mapping(target = "roles", ignore = true)
    })
    User mapOAuth2UserResourceToDomain(OAuth2UserResource resource);
}
