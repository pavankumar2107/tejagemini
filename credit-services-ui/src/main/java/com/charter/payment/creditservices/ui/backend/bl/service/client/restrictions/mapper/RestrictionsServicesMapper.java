package com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources.CustomerIdentityResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources.PaymentRestrictionEventResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources.PaymentRestrictionResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.restrictions.resources.UserResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.mapper.CreditServicesTransactionQueryMapper;
import org.mapstruct.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.ObjectUtils;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * CreditsQueryServicesMapper
 */
@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface RestrictionsServicesMapper {
    Logger log = LoggerFactory.getLogger(CreditServicesTransactionQueryMapper.class);

    CustomerIdentityModel mapCustomerIdentityResourceToModel(CustomerIdentityResource resource);

    RestrictionEvent mapPaymentRestrictionEventResourceToModel(PaymentRestrictionEventResource resource);

    @Mappings({
            @Mapping(target = "restrictionId", source = "id"),
    })
    RestrictionModel mapPaymentRestrictionResourceToModel(PaymentRestrictionResource resource);

    default List<RestrictionModel> mapPaymentRestrictionResourcesToModels(PaymentRestrictionResource[] resources) {
        if (resources == null) {
            return null;
        }

        List<RestrictionModel> restrictions = new ArrayList<>();
        for (PaymentRestrictionResource restriction : resources) {
            restrictions.add(this.mapPaymentRestrictionResourceToModel(restriction));
        }

        return restrictions;
    }
    @Mappings({
            @Mapping(target = "userId", source = "PNumber"),
            @Mapping(target = "name.forename", source = "firstName"),
            @Mapping(target = "name.surname", source = "lastName"),
            @Mapping(target = "name.combinedName", source = "combinedName"),

            @Mapping(target = "name.middleName", ignore = true)
    })
    UserResource mapUserDomainToUserResource(User user);

    @InheritInverseConfiguration
    BasicUserModel mapUserResourceToBasicUserDomain(UserResource user);

    default OffsetDateTime instantToOffsetDateTime(Instant instant) { return instant == null ? null : OffsetDateTime.ofInstant(instant, ZoneOffset.UTC); }
    default Instant offsetDateTimeToInstant(OffsetDateTime offsetDateTime) { return offsetDateTime == null ? null : offsetDateTime.toInstant(); }
    default Instant localDateToInstant(LocalDate localDate) {
        return localDate == null ? null : localDate.atStartOfDay().toInstant(ZoneOffset.UTC);
    }
    default LocalDate localDateToInstant(Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalDate();
    }
}
