package com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.mapper;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.*;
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
public interface CreditsQueryServicesMapper {
    Logger log = LoggerFactory.getLogger(CreditServicesTransactionQueryMapper.class);

    default List<AttachmentModel> mapAttachmentResourcesToAttachmentModels(AttachmentResource[] attachmentResources) {
        List<AttachmentModel> attachments = new ArrayList<>();
        if (attachmentResources == null) {
            return attachments;
        }

        for (AttachmentResource attachmentResource : attachmentResources) {
            attachments.add(mapAttachmentResourceToAttachmentModel(attachmentResource));
        }

        return attachments;
    }

    default List<LogModel> mapRequestLogResourcesToLogModels(RequestLogResource[] attachmentResources) {
        List<LogModel> logs = new ArrayList<>();
        if (attachmentResources == null) {
            return logs;
        }

        for (RequestLogResource logResource : attachmentResources) {
            logs.add(mapRequestLogResourceToLogModel(logResource));
        }

        return logs;
    }

    default Map<String, Map<String, RefundModel>> mapRefundRequestResourceMapToDomain(RefundRequestResource[] resources) {
        if (resources == null) return null;

        Map<String, Map<String, RefundModel>> cpsToRefunds = new HashMap<>();
        for (RefundRequestResource resource : resources) {
            String cpsTransId = resource.getOriginalDepositTransactionId();
            cpsToRefunds.putIfAbsent(cpsTransId, new HashMap<>());
            cpsToRefunds.get(cpsTransId).put(resource.getRefundRequestId(), mapRefundRequestResourceToDomainRefund(resource));
        }

        return cpsToRefunds;
    }

    default List<RefundModel> mapRefundRequestResourcesToDomainRefund(RefundRequestResource[] refundRequestResources) {
        List<RefundModel> refunds = new ArrayList<>();
        if (refundRequestResources == null) {
            return refunds;
        }

        for (RefundRequestResource refundRequestResource : refundRequestResources) {
            RefundModel refund = mapRefundRequestResourceToDomainRefund(refundRequestResource);
            refund.setTransactionId(refundRequestResource.getOriginalDepositTransactionId());
            refunds.add(refund);
        }

        return refunds;
    }

    RefundExceptionSource mapRefundFailureSourceResourceToDomain(RefundFailureSourceResource refundFailureSourceResource);

    default RefundExceptionModel mapRefundAttemptResourceToRefundExceptionModel(RefundAttemptResource resource) {
        if (resource == null || resource.getStatus() != RefundAttemptStatusResource.COMPLETE_ERROR) {
            return null;
        }

        RefundExceptionModel refundExceptionModel = new RefundExceptionModel();

        // FIXME refundExceptionModel.setRefundExceptionCode(Integer.parseInt(resource.getFailureReasonCode()));
        refundExceptionModel.setRefundExceptionCode(RefundExceptionCode.EFT_ACCOUNT_CLOSED);
        refundExceptionModel.setRefundExceptionId(resource.getRefundTransactionId());
        refundExceptionModel.setRefundAttemptSubmissionTimestamp(offsetDateTimeToInstant(resource.getSubmittedTimestamp()));

        // EPS-4175 NPE when mapping refund failures
        final RefundFailureResource failureResource = Optional.ofNullable(resource.getRefundFailure()).orElseGet(RefundFailureResource::new);
        refundExceptionModel.setSource(
            Optional.ofNullable(mapRefundFailureSourceResourceToDomain(failureResource.getFailureSource())).orElse(RefundExceptionSource.UNKNOWN)
        );
        refundExceptionModel.setRefundExceptionFileId(
            isEmpty(failureResource.getFileId()) ? "NA" : failureResource.getFileId()
        );
        refundExceptionModel.setRefundExceptionMessage(
            isEmpty(failureResource.getReasonMessage()) ? "UNKNOWN" : failureResource.getReasonMessage()
        );
        refundExceptionModel.setRefundExceptionTimestamp(failureResource.getTimestamp());

        return refundExceptionModel;
    }

    default List<RefundExceptionModel> mapRefundAttemptResourcesToRefundExceptionModels(List<RefundAttemptResource> refundAttemptResources) {
        if (refundAttemptResources == null) return null;
        return refundAttemptResources.stream().map(this::mapRefundAttemptResourceToRefundExceptionModel).filter(Objects::nonNull).collect(Collectors.toList());
    }

    default RefundRejectionModel mapRefundRequestLogResourceToRefundRejectionModel(RequestLogResource resource) {
        if (resource == null || resource.getType() != RequestLogTypeResource.APPROVAL_REJECTED) {
            return null;
        }

        RefundRejectionModel refundRejectionModel = new RefundRejectionModel();

        refundRejectionModel.setRefundRejectionId(resource.getRequestLogId());
        refundRejectionModel.setRefundRejectionTimestamp(resource.getTimestamp());
        refundRejectionModel.setRefundRejectionMessage(resource.getNote().replaceAll("^Refund Approval \\(REJECTED\\): \"(.+)\".$", "$1")); // remove parts of the auto-generated log which are used to explain the type

        return refundRejectionModel;
    }

    default List<RefundRejectionModel> mapRefundRequestLogResourcesToRefundRejectionModels(List<RequestLogResource> logResources) {
        if (logResources == null) return null;
        return logResources.stream().map(this::mapRefundRequestLogResourceToRefundRejectionModel).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Mappings({
            @Mapping(target = "initialRefundMethod", source = "refundMethod"),
            @Mapping(target = "reasonCode", source = "reasonCode"),
            @Mapping(target = "refundRequestType", source = "requestType"),
            @Mapping(target = "status", source = "status"),
            @Mapping(target = "paymentAllocations", source = "allocations"),

            @Mapping(target = "createdAt", source = "timestamp"),
            @Mapping(target = "approvedBy", source = "approver"),
            @Mapping(target = "refundType", source = "requestType"),

            @Mapping(target = "attachments", ignore = true),
            @Mapping(target = "logs", ignore = true),

            @Mapping(target = "refundAttempts", ignore = true),
            @Mapping(target = "billingAccount", ignore = true),
            @Mapping(target = "channel", ignore = true),
            @Mapping(target = "channelTransactionId", ignore = true),
            @Mapping(target = "handledExternally", ignore = true),
            @Mapping(target = "originalDepositTransactionId", ignore = true),
            //@Mapping(target = "paymentMethod", ignore = true),
            @Mapping(target = "approvalTimestamp", ignore = true)
    })
    RefundRequestResource mapRefundDomainToResource(RefundModel refund);

    @Mappings({
        @Mapping(target = "ban", source = "billingAccountNumber"),
        @Mapping(target = "scDivId", source = "spectrumCoreDivisionId"),
        @Mapping(target = "billerInstanceId", source = "billerInstance")
    })
    AllocationModel mapAllocationResourceToDomain(PaymentAllocationResource resource);

    @Mappings({
            @Mapping(target = "timestamp", source = "createdAt")
    })
    AllocationReversalModel mapAllocationReversalResourceToDomain(AllocationReversalResource resource);

    @InheritInverseConfiguration
    PaymentAllocationResource mapAllocationDomainToResource(AllocationModel allocationModel);

    BasicUserModel mapUserResourceToDomain(UserResource resource);

    @Mapping(target = "middleName", ignore = true)
    NameResource mapNameDomainToResource(NamePartsModel nameParts);

    @InheritInverseConfiguration
    @Mappings({
            @Mapping(target = "timestamp", source = "createdAt"),
            @Mapping(target = "transactionId", source = "originalDepositTransactionId"),
            @Mapping(target = "originalTransId", source = "originalDepositTransactionId"),
            //@Mapping(target = "refundPayment", source = "PaymentMethodResource") // TODO: Justin pls help with this mapping :)
            @Mapping(target = "exceptions", ignore = true),
            @Mapping(target = "rejections", ignore = true),
            //@Mapping(target = "refundRequestId", ignore = true),
    })
    RefundModel mapRefundRequestResourceToDomainRefund(RefundRequestResource refundRequest);
    @AfterMapping
    default void afterMapping(@MappingTarget RefundModel target, RefundRequestResource source) {
        List<RefundExceptionModel> exceptions = mapRefundAttemptResourcesToRefundExceptionModels(source.getRefundAttempts());
        if (!isEmpty(exceptions)) {
            exceptions.forEach(e -> e.setRefundExceptionHandled(source.getResolved()));
            target.setExceptions(exceptions);
        }

        List<RefundRejectionModel> rejections = mapRefundRequestLogResourcesToRefundRejectionModels(source.getLogs());
        target.setRejections(rejections);
    }

    @Mappings({
            @Mapping(target = "filename", source = "name"),
            @Mapping(target = "uploadTimestamp", source = "createdAt"),
            @Mapping(target = "comments", source = "comment"),
            @Mapping(target = "uploader", source = "uploadedBy"),
            @Mapping(target = "downloadURL", ignore = true),
    })
    AttachmentModel mapAttachmentResourceToAttachmentModel(AttachmentResource attachmentResource);

    @Mappings({
            @Mapping(target = "refundRequestId", ignore = true),
            @Mapping(target = "notes", source = "note")
    })
    LogModel mapRequestLogResourceToLogModel(RequestLogResource requestLogResource);

    @ValueMapping( source = MappingConstants.ANY_REMAINING, target = MappingConstants.NULL)
    PaymentExceptionsStatusResource mapRefundModelToPaymentExceptionsStatusResource(PaymentExceptionsStatus source);
    @ValueMapping( source = MappingConstants.ANY_REMAINING, target = MappingConstants.NULL)
    PaymentExceptionsStatus mapPaymentExceptionStatusResourceToModel(PaymentExceptionsStatusResource source);

    default ChargebackStatus mapChargebackStatusResourceToChargebackStatusModel(ChargebackStatusResource chargebackStatusResource) {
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

    default ChargebackResult mapChargebackStatusResourceToChargebackResultModel(ChargebackStatusResource chargebackStatusResource) {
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

    default ChargebackRepresentmentStatus mapChargebackStatusResourceToChargebackRepresentmentStatusModel(ChargebackRecordResource chargebackResource) {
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

    default ChargebackSource mapChargebackSourceResourceToModel(ChargebackSourceResource chargebackSourceResource) {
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

    default ChargebackSourceResource mapChargebackSourceToResource(ChargebackSource chargebackSource) {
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

    default List<PaymentExceptionModel> mapPaymentExceptionResourcesToModels(PaymentExceptionResource[] paymentExceptionResources) {
        List<PaymentExceptionModel> peModels = new ArrayList<>();
        for (PaymentExceptionResource pe : paymentExceptionResources) {
            if (pe instanceof ChargebackRecordResource) {
                peModels.add(mapChargebackRecordResourceToDomain((ChargebackRecordResource)pe));
            } else if (pe instanceof RefundRequestResource) {
                peModels.add(mapRefundRequestResourceToDomainRefund((RefundRequestResource)pe));
            } else if (pe instanceof ReturnRecordResource) {
                peModels.add(mapReturnRecordResourceToDomain((ReturnRecordResource)pe));
            } else if (pe instanceof MisappliedPaymentRequestResource) {
                peModels.add(mapMisappliedPaymentRequestResourceToDomain((MisappliedPaymentRequestResource)pe));
            } else {
                // do nothing, ignore it!
                log.warn("Ignoring unhandled PaymentException type in CS Query mapper: {}", pe.getClass());
            }
        }
        return peModels;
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
            @Mapping(target = "reasonCode", source = "reasonCode"),
            @Mapping(target = "events", source = "chargebackEvents"),
            @Mapping(target = "TDNumber", source = "tdNumber"),
            @Mapping(target = "agentName", source = "agentName"),
            @Mapping(target = "providerSpecificAttributes", source = "providerAttributes")
    })
    CreditCardChargebackModel mapChargebackRecordResourceToDomain(ChargebackRecordResource ChargebackRecordResource);

    @Mappings({
            @Mapping(target = "chargebackEventType", source = "eventType"),
            @Mapping(target = "chargebackEventTimestamp", source = "timestamp"),
            @Mapping(target = "chargebackEventId", source = "transactionId")
    })
    CreditCardChargebackEventModel mapChargebackEventResourceToDomain(ChargebackEventResource chargebackEventResource);

    @AfterMapping
    default void afterMapping(@MappingTarget CreditCardChargebackModel target, ChargebackRecordResource source) {
        ChargebackRepresentmentStatus representmentStatus = mapChargebackStatusResourceToChargebackRepresentmentStatusModel(source);
        target.setChargebackRepresentment(representmentStatus);
    }

    @InheritInverseConfiguration
    @Mappings({
            @Mapping(target = "chargebackStatus", ignore = true),
            @Mapping(target = "cardType", ignore = true),
    })
    ChargebackRecordResource mapChargebackModelToResource(CreditCardChargebackModel chargeback);

    default List<CreditCardChargebackModel> mapChargebackRecordResourcesToModels(ChargebackRecordResource[] resources) {
        if (resources == null) {
            return null;
        }

        List<CreditCardChargebackModel> models = new ArrayList<>();
        for (ChargebackRecordResource resource : resources) {
            models.add(this.mapChargebackRecordResourceToDomain(resource));
        }

        return models;
    }

    @Mappings({
            @Mapping(target = "line", source = "lineNumber"),
            @Mapping(target = "message", source = "failureReason"),
            @Mapping(target = "rawPde", source = "rawPde")
    })
    UploadParseError mapFailedChargebackCreationResourceToChargebackParseErrorModel(FailedChargebackCreationResource failedChargebackCreationResource);

    default List<UploadParseError> mapFailedChargebackCreationResourcesToChargebackParseErrorModels(FailedChargebackCreationResource[] failedChargebackCreationResources) {
        if (failedChargebackCreationResources == null) {
            return null;
        }

        List<UploadParseError> uploadParseErrors = new ArrayList<>();
        for (FailedChargebackCreationResource failedChargebackCreationResource : failedChargebackCreationResources) {
            uploadParseErrors.add(this.mapFailedChargebackCreationResourceToChargebackParseErrorModel(failedChargebackCreationResource));
        }

        return uploadParseErrors;
    }

    @Mappings({
            @Mapping(target = "line", source = "lineNumber"),
            @Mapping(target = "message", source = "failureReason")
    })
    UploadParseError mapFailedReturnCreationResourceToReturnParseErrorModel(FailedReturnCreationResource failedReturnCreationResource);

    default List<UploadParseError> mapFailedReturnCreationResourcesToReturnParseErrorModels(FailedReturnCreationResource[] failedReturnCreationResources) {
        if (failedReturnCreationResources == null) {
            return null;
        }

        List<UploadParseError> uploadParseErrors = new ArrayList<>();
        for (FailedReturnCreationResource failedReturnCreationResource : failedReturnCreationResources) {
            uploadParseErrors.add(this.mapFailedReturnCreationResourceToReturnParseErrorModel(failedReturnCreationResource));
        }

        return uploadParseErrors;
    }

    @Mappings({
            @Mapping(target = "totalRecordsCount", source = "totalRecords"),
            @Mapping(target = "processedRecordsCount", source = "processedRecords"),
            @Mapping(target = "unprocessedRecordsCount", source = "unprocessedRecords"),
            @Mapping(target = "failedRefundsCount", source = "failedRefunds"),
            @Mapping(target = "failedRecordsCount", source = "failedRecords"),
            @Mapping(target = "uploader", source = "uploadedBy")
    })
    CreditCardChargebackFileUploadRecordModel mapChargebackFileSummaryResourceToDomain(ChargebackFileSummaryResource resource);

    @Mappings({
        @Mapping(target = "totalRecordsCount", source = "totalRecords"),
        @Mapping(target = "processedRecordsCount", source = "processedRecords"),
        @Mapping(target = "unprocessedRecordsCount", source = "unprocessedRecords"),
        @Mapping(target = "failedRefundsCount", source = "failedRefunds"),
        @Mapping(target = "failedRecordsCount", source = "failedRecords"),
        @Mapping(target = "uploader", source = "uploadedBy")
    })
    RefundFileUploadRecordModel mapRefundFileSummaryResourceToDomain(RefundFileSummaryResource resource);

    default  List<UploadParseError> mapFailedRefundCreationResourcesToUploadParseErrorModels(FailedRefundCreationResource[] resources){
        if (resources == null){
            return null;
        }
        List<UploadParseError> uploadParseErrors = new ArrayList<>();
        for(FailedRefundCreationResource resource: resources){
            uploadParseErrors.add(mapFailedRefundCreationResourceToUploadParseErrorModel(resource));
        }
        return uploadParseErrors;
    }

    @Mappings({
            @Mapping(target = "line", source = "lineNumber"),
            @Mapping(target = "message", source = "failureReason")
    })
    UploadParseError mapFailedRefundCreationResourceToUploadParseErrorModel(FailedRefundCreationResource failedChargebackCreationResource);

    @Mappings({
            @Mapping(target = "line", source = "lineNumber"),
            @Mapping(target = "message", source = "failureReason")
    })
    UploadParseError mapFailedChargebackCreationResourceToChargebackParseErrorModel(FailedPaymentExceptionCreationResource failedChargebackCreationResource);

    default List<ReturnFileUploadRecordModel> mapReturnFileSummaryResourcesToDomain(ReturnFileSummaryResource[] resources) {
        List<ReturnFileUploadRecordModel> returnFiles = new ArrayList<>();

        for (ReturnFileSummaryResource resource : resources) {
            returnFiles.add(this.mapReturnFileSummaryResourceToDomain(resource));
        }

        return returnFiles;
    }

    @Mappings({
            @Mapping(target = "totalRecordsCount", source = "totalRecords"),
            @Mapping(target = "processedRecordsCount", source = "processedRecords"),
            @Mapping(target = "unprocessedRecordsCount", source = "unprocessedRecords"),
            @Mapping(target = "failedRecordsCount", source = "failedRecords"),
            @Mapping(target = "source", source = "returnSource"),
            @Mapping(target = "uploader", source = "uploadedBy")
    })
    ReturnFileUploadRecordModel mapReturnFileSummaryResourceToDomain(ReturnFileSummaryResource resource);

    @Mappings({
            @Mapping(target = "returnEventTimestamp", source = "createdAt")
    })
    ElectronicFundsTransferReturnEventModel mapReturnEventResourceToModel(ReturnEventResource resource);

    @Mappings({
            @Mapping(target = "originalTransId", source = "originalDepositTransactionId"),
            @Mapping(target = "allocations", source = "paymentAllocations"),
            @Mapping(target = "returnTimestamp", source = "ecpReturnDate"),
            @Mapping(target = "forteReturnTimestamp", source = "forteReturnDate"),
            @Mapping(target = "returnAmount", source = "returnAmountDue"),
            @Mapping(target = "returnAmountCollected", source = "returnAmountCollected"),
            @Mapping(target = "returnFee", source = "feeAmountDue"),
            @Mapping(target = "returnFeeCollected", source = "feeAmountCollected"),
            @Mapping(target = "returnReasonCode", source = "reasonCode"),
            @Mapping(target = "exception", ignore = true),
    })
    ElectronicFundsTransferReturnModel mapReturnRecordResourceToDomain(ReturnRecordResource resource);
    @AfterMapping
    default void afterMapping(@MappingTarget ElectronicFundsTransferReturnModel target, ReturnRecordResource source) {
        if (source.isException()) {
            ElectronicFundsTransferReturnExceptionModel exception = new ElectronicFundsTransferReturnExceptionModel();
            exception.setHandled(source.isApproved());
            exception.setHandledBy(this.mapUserResourceToDomain(source.getApprovedBy()));
            exception.setHandledNotes(source.getNotes());

            target.setException(exception);
        }
    }

    default List<ElectronicFundsTransferReturnModel> mapReturnRecordResourcesToDomain(ReturnRecordResource[] resources) {
        List<ElectronicFundsTransferReturnModel> returns = new ArrayList<>();

        for (ReturnRecordResource resource : resources) {
            returns.add(this.mapReturnRecordResourceToDomain(resource));
        }

        return returns;
    }

    default List<UploadParseError> mapFailedReturnCreationResourcesToReturnParseErrorModels(FailedReturnsCreationResource[] failedReturnCreationResources) {
        if (failedReturnCreationResources == null) {
            return null;
        }

        List<UploadParseError> uploadParseErrors = new ArrayList<>();
        for (FailedReturnsCreationResource failedReturnsCreationResource : failedReturnCreationResources) {
            uploadParseErrors.add(this.mapFailedReturnCreationResourceToReturnParseErrorModel(failedReturnsCreationResource));
        }

        return uploadParseErrors;
    }

    @Mappings({
            @Mapping(target = "line", source = "lineNumber"),
            @Mapping(target = "message", source = "failureReason")
    })
    UploadParseError mapFailedReturnCreationResourceToReturnParseErrorModel(FailedReturnsCreationResource FailedReturnsCreationResource);
    default List<CreditCardChargebackFileUploadRecordModel> mapChargebackFileSummaryResourcesToDomain(ChargebackFileSummaryResource[] resources) {
        if (resources == null) {
            return null;
        }

        List<CreditCardChargebackFileUploadRecordModel> chargebackFileUploadRecords = new ArrayList<>();
        for (ChargebackFileSummaryResource resource : resources) {
            chargebackFileUploadRecords.add(this.mapChargebackFileSummaryResourceToDomain(resource));
        }

        return chargebackFileUploadRecords;
    }

    default List<RefundFileUploadRecordModel> mapRefundFileSummaryResourcesToDomain(RefundFileSummaryResource[] resources) {
        if (resources == null) {
            return null;
        }

        List<RefundFileUploadRecordModel> refundFileUploadRecords = new ArrayList<>();
        for (RefundFileSummaryResource resource : resources) {
            refundFileUploadRecords.add(this.mapRefundFileSummaryResourceToDomain(resource));
        }

        return refundFileUploadRecords;
    }

    @Mapping(target = "name", source = "code")
    EFTReturnReasonCodeModel mapReturnReasonCodeResourceToDomain(ReturnReasonCodeDetailResource resource);

    @Mappings({
        @Mapping(target = "allocations", source = "paymentAllocations"),
        @Mapping(target = "originalTransId", source = "originalDepositTransactionId"),
    })
    MisappliedPaymentRequestModel mapMisappliedPaymentRequestResourceToDomain(MisappliedPaymentRequestResource source);
    @InheritInverseConfiguration
    MisappliedPaymentRequestResource mapMisappliedPaymentRequestDomainToResource(MisappliedPaymentRequestModel source);

    default List<MisappliedPaymentRequestModel> mapMisappliedPaymentRequestResourcesToModels(MisappliedPaymentRequestResource[] resources) {
        if (resources == null) {
            return null;
        }

        List<MisappliedPaymentRequestModel> models = new ArrayList<>();
        for (MisappliedPaymentRequestResource resource : resources) {
            models.add(this.mapMisappliedPaymentRequestResourceToDomain(resource));
        }

        return models;
    }

    default OffsetDateTime instantToOffsetDateTime(Instant instant) { return instant == null ? null : OffsetDateTime.ofInstant(instant, ZoneOffset.UTC); }
    default Instant offsetDateTimeToInstant(OffsetDateTime offsetDateTime) { return offsetDateTime == null ? null : offsetDateTime.toInstant(); }
    default Instant localDateToInstant(LocalDate localDate) {
        return localDate == null ? null : localDate.atStartOfDay().toInstant(ZoneOffset.UTC);
    }
    default LocalDate localDateToInstant(Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalDate();
    }
}
