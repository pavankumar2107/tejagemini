package com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.AccountModel;
import com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.resource.AccountResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.paymenthelper.resource.AccountSearchResultResource;
import org.mapstruct.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.isNull;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface PaymentHelperServicesMapper {
    AccountModel mapAccountResourceToModel(AccountResource resource);

    default List<AccountModel> mapAccountSearchResultResourceToModel(AccountSearchResultResource resource) {
        if (isNull(resource)) return new ArrayList<>();

        return resource.getSpcAccountDivisionList()
                .stream()
                .map(this::mapAccountResourceToModel)
                .collect(Collectors.toList());
    }
}
