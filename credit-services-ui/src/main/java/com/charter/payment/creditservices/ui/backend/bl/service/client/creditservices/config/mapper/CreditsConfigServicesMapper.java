package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.config.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.RefundExceptionCode;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentExceptionsStatus;
import org.mapstruct.*;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

/**
 * CreditsQueryServicesMapper
 */
@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR, collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface CreditsConfigServicesMapper {
    default Instant offsetDateTimeToInstant(OffsetDateTime offsetDateTime) { return offsetDateTime.toInstant(); }
}
