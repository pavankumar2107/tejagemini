package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.api.model.mapper.ReversalAllocationModel;
import com.charter.payment.creditservices.ui.backend.bl.auth.CreditServicesAuthenticationHandler;
import com.charter.payment.creditservices.ui.backend.bl.auth.sso.User;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.ingest.resources.*;
import org.mapstruct.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

@Mapper(
        componentModel = "spring",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED
)
public abstract class CreditsIngestServicesMapper {

    Logger log = LoggerFactory.getLogger(CreditsIngestServicesMapper.class);

    @Autowired
    private CreditServicesAuthenticationHandler authHandler;

    @Mappings({
            @Mapping(target = "initialRefundMethod", source = "refundMethod"),
            @Mapping(target = "refundRequestType", source = "requestType"),
            @Mapping(target = "status", source = "status"),
            @Mapping(target = "paymentAllocations", source = "allocations"),
            @Mapping(target = "originalDepositTransactionId", source = "transactionId"),

            @Mapping(target = "createdAt", source = "timestamp"),
            @Mapping(target = "approvedBy", source = "approver"),
            @Mapping(target = "refundType", source = "requestType"),

            @Mapping(target = "resolved", ignore = true),
            @Mapping(target = "refundAttempts", ignore = true),
            @Mapping(target = "billingAccount", ignore = true),
            @Mapping(target = "channel", ignore = true),
            @Mapping(target = "channelTransactionId", ignore = true),
            @Mapping(target = "handledExternally", ignore = true),
            @Mapping(target = "approvalTimestamp", ignore = true),

            @Mapping(target = "attachments", ignore = true),
            @Mapping(target = "logs", ignore = true)
    })
    public abstract RefundRequestResource mapRefundDomainToResource(RefundModel refund);

    public abstract List<RefundRequestResource> mapRefundDomainsToResources(List<RefundModel> refund);

    @AfterMapping
    public void afterMapping(@MappingTarget RefundRequestResource target, RefundModel source) {
        target.setOriginalDepositTransactionId(source.getOriginalTransId());
    }

    @InheritConfiguration(name = "mapRefundDomainToResource")
    @Mapping(target = "attachments", source = "attachments")
    @Mapping(target = "logs", source = "logs")
    @IterableMapping(qualifiedByName = "defaultRefundLogMapper")
    public abstract RefundRequestResource mapRefundSubmissionDomainToResource(RefundSubmissionModel refund);

    @AfterMapping
    public void afterMapping(@MappingTarget RefundRequestResource target, RefundSubmissionModel source) {
        // convert attachments from RefundSubmission
        List<AttachmentResource> attachmentResources = new ArrayList<>();

        if (source.getAttachments() != null) {
            for (int i = 0; i < source.getAttachments().size(); i++) {
                AttachmentModel attachmentModel = source.getAttachments().get(i);
                String attachmentData = source.getAttachmentData().get(i);

                int commaIndex = attachmentData.indexOf(',');
                if (commaIndex != -1) {
                    // if the data contains a comma, remove the js header (note: we could extract the user defined mimetype here)
                    attachmentData = attachmentData.substring(commaIndex + 1);
                }

                AttachmentResource attachmentResource = mapAttachmentModelToAttachmentResource(attachmentModel);
                attachmentResource.setData(attachmentData);
                attachmentResource.setUploadedBy(mapUserDomainToUserResource(authHandler.getCurrentUser()));

                attachmentResources.add(attachmentResource);
            }
        }

        target.setAttachments(attachmentResources);
    }

    @Mappings({
            @Mapping(target = "name", source = "filename"),
            @Mapping(target = "createdAt", source = "uploadTimestamp"),
            @Mapping(target = "comment", source = "comments"),
            @Mapping(target = "mimeType", ignore = true),
            @Mapping(target = "attachmentId", ignore = true),
            @Mapping(target = "uploadedBy", source = "uploader"),
            @Mapping(target = "data", ignore = true)
    })
    public abstract AttachmentResource mapAttachmentModelToAttachmentResource(AttachmentModel attachment);

    @InheritInverseConfiguration
    @Mapping(target = "exceptions", ignore = true)
    @Mapping(target = "rejections", ignore = true)
    public abstract RefundModel mapRefundResourceToDomain(RefundRequestResource refundRequest);

    public abstract RefundMethodResource mapRefundMethodToRefundMethodResource(RefundMethod refundMethod);
    public abstract PaymentExceptionStatusResource mapRefundStatusToPaymentExceptionsStatusResource(PaymentExceptionsStatus PaymentExceptionsStatus);

    @InheritConfiguration(name = "mapRefundDomainToResource")
    public abstract RefundRequestUpdateResource mapRefundDomainToRefundRequestUpdateResource(RefundModel refund);

    public List<PaymentAllocationResource> mapAllocationsDomainToResource(List<AllocationModel> allocations) {
        if (allocations == null) {
            return null;
        }

        List<PaymentAllocationResource> paymentAllocationResources = new ArrayList<>();

        for (AllocationModel allocation : allocations) {
            paymentAllocationResources.add(mapAllocationDomainToResource(allocation));
        }

        return paymentAllocationResources;
    }

    public List<ReversalAllocationResource> mapReversalAllocationsDomainToResources(List<ReversalAllocationModel> allocations) {
        if (allocations == null) {
            return null;
        }

        List<ReversalAllocationResource> resources = new ArrayList<>();
        for (ReversalAllocationModel allocation : allocations) {
            resources.add(mapReversalAllocationDomainToResource(allocation));
        }

        return resources;
    }
    @Mappings({
            @Mapping(target = "billerInstance", source = "billerInstanceId"),
            @Mapping(target = "billingAccountNumber", source = "ban"),
            @Mapping(target = "spectrumCoreDivisionId", source = "scDivId"),
    })
    public abstract ReversalAllocationResource mapReversalAllocationDomainToResource(ReversalAllocationModel allocation);

    @Mappings({
            @Mapping(target = "billerInstance", source = "billerInstanceId"),
            @Mapping(target = "billingAccountNumber", source = "ban"),
            @Mapping(target = "spectrumCoreDivisionId", source = "scDivId"),
    })
    public abstract PaymentAllocationResource mapAllocationDomainToResource(AllocationModel allocation);

    @InheritConfiguration(name = "mapDomainUserToUserResource")
    public abstract UserResource mapDomainBasicUserToUserResource(BasicUserModel user);

    @InheritInverseConfiguration(name = "mapUserDomainToUserResource")
    @Mappings({
            @Mapping(target = "authHash", ignore = true),
            @Mapping(target = "OAuthUID", ignore = true),
            @Mapping(target = "roles", ignore = true)
    })
    public abstract User mapUserResourceToUserDomain(UserResource userResource);

    @Mappings({
            @Mapping(target = "name", source = "filename"),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "comment", ignore = true),
            @Mapping(target = "fileSize", ignore = true),
            @Mapping(target = "mimeType", ignore = true),
            @Mapping(target = "refundRequestId", ignore = true),
            @Mapping(target = "attachmentId", ignore = true),
            @Mapping(target = "uploadedBy", ignore = true) // Retrieved from authHandler in REST client
    })
    public abstract AttachmentNewResource mapAttachmentUploadModelToAttachmentNewResource(AttachmentUploadModel attachmentUpload);

    public abstract NamePartsModel mapNameResourceToDomain(NameResource resource);
    @Mapping(target = "middleName", ignore = true)
    public abstract NameResource mapNameDomainToResource(NamePartsModel name);

    @Mappings({
            @Mapping(target = "filename", source = "name"),
            @Mapping(target = "uploadTimestamp", source = "createdAt"),
            @Mapping(target = "comments", source = "comment"),
            @Mapping(target = "uploader", source = "uploadedBy"),
            @Mapping(target = "downloadURL", ignore = true),
    })
    public abstract AttachmentModel mapAttachmentResourceToAttachmentModel(AttachmentResource attachmentResource);

    @Mappings({
            @Mapping(target = "userId", source = "PNumber"),
            @Mapping(target = "name", ignore = true),
            @Mapping(target = "name.combinedName", source = "combinedName"),
            @Mapping(target = "name.forename", source = "firstName"),
            @Mapping(target = "name.surname", source = "lastName"),
            @Mapping(target = "emailAddress", source = "emailAddress"),
    })
    public abstract BasicUserModel mapUserToBasicUserModel(User user);

    @Mappings({
            @Mapping(target = "note", source = "notes")
    })
    @Named(value = "defaultRefundLogMapper")
    public abstract RequestLogResource mapLogModelToRequestLogResource(LogModel log);

    @AfterMapping
    public void afterMapping(@MappingTarget RequestLogResource target, LogModel source) {
        target.setUser(mapUserDomainToUserResource(authHandler.getCurrentUser()));
    }

    @InheritConfiguration(name = "mapLogModelToRequestLogResource")
    public abstract NewRequestLogResource mapLogModelToRequestLogNewResource(LogModel log);

    // reverse mappings
    @InheritInverseConfiguration
    @Mappings({
            @Mapping(target = "refundRequestId", ignore = true)
    })
    public abstract LogModel mapRequestLogResourceToLogModel(RequestLogResource requestLogResource);

    @InheritInverseConfiguration
    public abstract BasicUserModel mapUserResourceToBasicUserDomain(UserResource user);

    @Mappings({
            @Mapping(target = "userId", source = "PNumber"),
            @Mapping(target = "name.forename", source = "firstName"),
            @Mapping(target = "name.surname", source = "lastName"),
            @Mapping(target = "name.combinedName", source = "combinedName"),

            @Mapping(target = "name.middleName", ignore = true)
    })
    public abstract UserResource mapUserDomainToUserResource(User user);


    @InheritInverseConfiguration
    @Mappings({
            @Mapping(target = "transactionId", source = "originalDepositTransactionId"),
            @Mapping(target = "timestamp", source = "createdAt"),
            //@Mapping(target = "refundPayment", source = "PaymentMethodResource") // TODO: Justin pls help with this mapping :)
            @Mapping(target = "exceptions", ignore = true),
            @Mapping(target = "rejections", ignore = true),
            @Mapping(target = "refundRequestId", ignore = true),

    })
    public abstract RefundModel mapRefundRequestResourceToDomainRefund(RefundRequestResource refundRequest);


    @InheritConfiguration(name = "mapRefundResourceToDomain")
    @Mappings({
            @Mapping(target = "status", source = "status")
    })
    public abstract RefundModel mapRefundRequestUpdateResourceToDomainRefund(RefundRequestUpdateResource refundRequest);


    @InheritInverseConfiguration
    public abstract AllocationModel mapPaymentAllocationResourceToDomainAllocation(PaymentAllocationResource paymentAllocationResource);

    public abstract AttachmentModel mapAttachmentUpdateResourceToDomain(AttachmentUpdateResource resource);

    @Mapping(target = "previousComment", ignore = true)
    public abstract AttachmentUpdateResource mapAttachmentUpdateDomainToResource(AttachmentModel attachment);


    public ChargebackStatus mapChargebackStatusResourceToChargebackStatusModel(ChargebackStatusResource chargebackStatusResource) {
        switch (chargebackStatusResource) {
            case RECEIVED:
                return ChargebackStatus.RESPONSE_NEEDED;
            case CHALLENGED:
                return ChargebackStatus.REPRESENTMENT;
            case ACCEPTED:
            case AUTO_ACCEPTED:
            case CHALLENGED_LOST:
            case CHALLENGED_WON:
            case COMPLIANCE:
            case DECISIONED_BY_BANK:
                return ChargebackStatus.FINALIZED;
        }
        return null;
    }

    public ChargebackResult mapChargebackStatusResourceToChargebackResultModel(ChargebackStatusResource chargebackStatusResource) {
        if (mapChargebackStatusResourceToChargebackStatusModel(chargebackStatusResource) == ChargebackStatus.FINALIZED) {
            switch (chargebackStatusResource) {
                case ACCEPTED:
                case AUTO_ACCEPTED:
                case CHALLENGED_LOST:
                case COMPLIANCE:
                    return ChargebackResult.LOST;
                case CHALLENGED_WON:
                case DECISIONED_BY_BANK:
                    return ChargebackResult.WON;
            }
        }
        return null;
    }

    public ChargebackRepresentmentStatus mapChargebackStatusResourceToChargebackRepresentmentStatusModel(ChargebackRecordResource chargebackResource) {
        if (ObjectUtils.isEmpty(chargebackResource.getPaymentAllocations())) {
            return ChargebackRepresentmentStatus.UNALLOCATED;
        }

        ChargebackStatusResource status = chargebackResource.getChargebackStatus();

        if (
                mapChargebackStatusResourceToChargebackStatusModel(status) != ChargebackStatus.FINALIZED &&
                        mapChargebackStatusResourceToChargebackStatusModel(status) != ChargebackStatus.REPRESENTMENT
        ) {
            return ChargebackRepresentmentStatus.UNHANDLED;
        } else {
            switch (status) {
                case ACCEPTED:
                    return ChargebackRepresentmentStatus.ACCEPTED;
                case AUTO_ACCEPTED:
                    return ChargebackRepresentmentStatus.AUTO_ACCEPTED;
                case COMPLIANCE:
                    return ChargebackRepresentmentStatus.COMPLIANCE;
                case DECISIONED_BY_BANK:
                    return ChargebackRepresentmentStatus.DECIDED_BY_BANK;
                case CHALLENGED:
                case CHALLENGED_LOST:
                case CHALLENGED_WON:
                    return ChargebackRepresentmentStatus.CHALLENGED;
            }
        }
        return null;
    }

    public ChargebackSource mapChargebackSourceResourceToModel(ChargebackSourceResource chargebackSourceResource) {
        switch (chargebackSourceResource) {
            case AMEX:
                return ChargebackSource.AMEX;
            case Discover:
                return ChargebackSource.DISCOVER;
            case Chase:
                return ChargebackSource.CHASE;
        }
        return null;
    }

    public ChargebackSourceResource mapChargebackSourceToResource(ChargebackSource chargebackSource) {
        switch (chargebackSource) {
            case AMEX:
                return ChargebackSourceResource.AMEX;
            case DISCOVER:
                return ChargebackSourceResource.Discover;
            case CHASE:
                return ChargebackSourceResource.Chase;
        }
        return null;
    }

    @Mappings({
            @Mapping(target = "originalTransId", source = "depositTransactionId"),
            @Mapping(target = "originalTransDate", source = "originalTransactionDate"),
            @Mapping(target = "originalTransAmount", source = "originalTransactionAmount"),
            @Mapping(target = "cardType", source = "cardType"),
            @Mapping(target = "cardToken", source = "token"),
            @Mapping(target = "inquiry", source = "inquiry"),
            @Mapping(target = "allocations", source = "paymentAllocations"),
            @Mapping(target = "chargebackStatus", source = "chargebackStatus"),
            @Mapping(target = "chargebackResult", source = "chargebackStatus"),
            @Mapping(target = "chargebackInitiatedDate", source = "chargebackDate"),
            @Mapping(target = "chargebackAmount", source = "amount"),
            @Mapping(target = "chargebackRepresentment", ignore = true),
            @Mapping(target = "responseDueDate", source = "responseDueDate"),
            @Mapping(target = "reasonCode", source = "reasonCode"),
            @Mapping(target = "events", ignore = true),
            @Mapping(target = "TDNumber", source = "tdNumber"),
            @Mapping(target = "agentName", source = "agentName"),
            @Mapping(target = "providerSpecificAttributes", source = "providerAttributes")
    })
    public abstract CreditCardChargebackModel mapChargebackRecordResourceToDomain(ChargebackRecordResource ChargebackRecordResource);

    @AfterMapping
    public void afterMapping(@MappingTarget CreditCardChargebackModel target, ChargebackRecordResource source) {
        ChargebackRepresentmentStatus representmentStatus = mapChargebackStatusResourceToChargebackRepresentmentStatusModel(source);
        target.setChargebackRepresentment(representmentStatus);
    }

    @InheritInverseConfiguration
    @Mappings({
            @Mapping(target = "chargebackStatus", ignore = true),
            @Mapping(target = "cardType", ignore = true),
    })
    public abstract ChargebackRecordResource mapChargebackModelToResource(CreditCardChargebackModel chargeback);
    @AfterMapping
    public void afterMapping(@MappingTarget ChargebackRecordResource target, CreditCardChargebackModel source) {
        target.setChargebackStatus(getChargebackStatusFromChargebackModel(source, false));
    }

    @Mappings({
            @Mapping(target = "status", ignore = true),
            @Mapping(target = "paymentAllocations", source = "allocations"),
    })
    public abstract ChargebackRecordUpdateResource mapChargebackModelToUpdateResource(CreditCardChargebackModel chargeback);
    @AfterMapping
    public void afterMapping(@MappingTarget ChargebackRecordUpdateResource target, CreditCardChargebackModel source) {
        target.setStatus(getChargebackStatusFromChargebackModel(source, true));
    }

    public abstract ReturnFeeReversalResource mapReturnFeeReversalDomainToResource(ReturnFeeReversalModel reversal);
    public abstract ReturnFeeReversalModel mapReturnFeeReversalResourceToDomain(ReturnFeeReversalResource reversalResource);
    public abstract RefundReversalResource mapRefundReversalDomainToResource(RefundReversalModel reversal);
    public abstract RefundReversalModel mapRefundReversalResourceToDomain(RefundReversalResource reversalResource);

    @InheritInverseConfiguration(name="mapReversalAllocationDomainToResource")
    public abstract ReversalAllocationModel mapRefundReversalAllocationResourceToDomain(ReversalAllocationResource reversalAllocationResource);

    public abstract NewMisappliedPaymentRequestResource mapMisappliedPaymentRequestToResource(NewMisappliedPaymentRequestModel model);

    @Mappings({
            @Mapping(target = "originalTransId", source = "originalDepositTransactionId"),
            @Mapping(target = "allocations", source = "paymentAllocations")
    })
    public abstract MisappliedPaymentRequestModel mapMisappliedPaymentRequestResourceToDomain(MisappliedPaymentRequestResource resource);

    public ChargebackStatusResource getChargebackStatusFromChargebackModel(CreditCardChargebackModel source, boolean isUpdate) {
        ChargebackRepresentmentStatus representmentStatus = source.getChargebackRepresentment();
        ChargebackStatus chargebackStatus = source.getChargebackStatus();
        ChargebackResult chargebackResult = source.getChargebackResult();

        ChargebackStatusResource chargebackStatusResource = null;

        switch (representmentStatus) {
            case ACCEPTED:
                chargebackStatusResource = ChargebackStatusResource.ACCEPTED;
                break;
            case AUTO_ACCEPTED:
                chargebackStatusResource = ChargebackStatusResource.AUTO_ACCEPTED;
                break;
            case UNHANDLED:
            case UNALLOCATED:
                chargebackStatusResource = ChargebackStatusResource.RECEIVED;
                break;
            case CHALLENGED:
                chargebackStatusResource = ChargebackStatusResource.CHALLENGED;
                break;
            case COMPLIANCE:
                chargebackStatusResource = ChargebackStatusResource.COMPLIANCE;
                break;
            case DECIDED_BY_BANK:
                chargebackStatusResource = ChargebackStatusResource.DECISIONED_BY_BANK;
        }

        if (chargebackStatus == ChargebackStatus.FINALIZED) {
            if (chargebackResult == ChargebackResult.WON) {
                chargebackStatusResource = ChargebackStatusResource.CHALLENGED_WON;
            } else if (chargebackResult == ChargebackResult.LOST) {
                if (representmentStatus == ChargebackRepresentmentStatus.CHALLENGED) {
                    if (isUpdate) {
                        chargebackStatusResource = ChargebackStatusResource.CHALLENGED;
                    } else {
                        chargebackStatusResource = ChargebackStatusResource.CHALLENGED_LOST;
                    }
                } else {
                    chargebackStatusResource = ChargebackStatusResource.ACCEPTED;
                }
            }
        }

        return chargebackStatusResource;
    }

    public PaymentExceptionsStatus mapRefundAttemptStatusToRefundStatus(RefundAttemptStatusResource statusResource) {
        switch (statusResource) {
            case PENDING:
            case SUBMITTED:
                return PaymentExceptionsStatus.SUBMITTED;
            case COMPLETE:
                return PaymentExceptionsStatus.COMPLETE;
            case COMPLETE_ERROR:
                return PaymentExceptionsStatus.EXCEPTION;
            default:
                log.error("Retrieved Unexpected RefundAttemptStatus: " + statusResource);
        }

        return null;
    }

    /* Helper methods for Mapper */
    public OffsetDateTime fromInstant(Instant instant) {
        return instant == null ? null : OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
    public Instant toInstant(OffsetDateTime offsetDateTime) {
        return offsetDateTime == null ? null : offsetDateTime.toInstant();
    }
    public Instant localDateToInstant(LocalDate localDate) {
        return localDate == null ? null : localDate.atStartOfDay().toInstant(ZoneOffset.UTC);
    }
    public LocalDate localDateToInstant(Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalDate();
    }
}