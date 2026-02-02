package com.charter.payment.creditservices.ui.backend.api.model.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.BlacklistFileModel;
import com.charter.payment.creditservices.ui.backend.api.model.UploadParseError;
import com.charter.payment.creditservices.ui.backend.api.model.UserModel;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.FailedReturnCreationResource;
import com.charter.payment.paymentmethods.blacklist.client.resource.BlacklistFileResource;
import com.charter.payment.paymentmethods.blacklist.client.resource.FailedBlacklistCreationAttemptResource;
import org.mapstruct.*;

import java.util.ArrayList;
import java.util.List;

/**
 * CreditServicesUIBackendAPIMapper
 */
@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface CreditServicesUIBackendAPIMapper {
    @Mappings({
            @Mapping(target = "name.forename", source = "firstName"),
            @Mapping(target = "name.surname", source = "lastName"),
            @Mapping(target = "name.combinedName", source = "combinedName"),
            @Mapping(target = "availableOrganizations", expression = "java(user.getOrganizationRolePermissions().keySet().stream().toList())")
    })
    UserModel mapUserDomainToResource(User user);

    BlacklistFileModel mapBlacklistFileResourceToDomain(BlacklistFileResource resource);
    List<BlacklistFileModel> mapBlacklistFileResourcesToDomain(List<BlacklistFileResource> resource);

    @Mappings({
            @Mapping(target = "line", source = "lineNumber"),
            @Mapping(target = "message", source = "failureReason")
    })
    UploadParseError mapFailedBlacklistCreationResourceToBlacklistParseErrorModel(FailedBlacklistCreationAttemptResource failedBlacklistCreationAttemptResource);

    default List<UploadParseError> mapFailedBlacklistCreationResourcesToBlacklistParseErrorModels(FailedBlacklistCreationAttemptResource[] failedBlacklistCreationResources) {
        if (failedBlacklistCreationResources == null) {
            return null;
        }

        List<UploadParseError> uploadParseErrors = new ArrayList<>();
        for (FailedBlacklistCreationAttemptResource failedBlaclistCreationResource : failedBlacklistCreationResources) {
            uploadParseErrors.add(this.mapFailedBlacklistCreationResourceToBlacklistParseErrorModel(failedBlaclistCreationResource));
        }

        return uploadParseErrors;
    }
}
