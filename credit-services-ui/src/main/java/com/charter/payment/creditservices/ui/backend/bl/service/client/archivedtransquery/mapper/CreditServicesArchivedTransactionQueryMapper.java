package com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.mapper;

import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.*;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.EFTPaymentMethodResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.NameResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.archivedtransquery.resource.PaymentAllocationResource;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.*;
import com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.RefundRequestResource;
import org.mapstruct.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface CreditServicesArchivedTransactionQueryMapper {
    Logger log = LoggerFactory.getLogger(CreditServicesArchivedTransactionQueryMapper.class);

    default List<ArchivedTransactionModel> mapPaymentTransactionResourceListToDomain(List<PaymentTransactionResource> transactions) {
        if (transactions == null) return null;

        List<ArchivedTransactionModel> mappedPaymentTransactions = new ArrayList<>();
        for (PaymentTransactionResource resource : transactions) {
            try {
                mappedPaymentTransactions.add(mapPaymentTransactionResourceToDomain(resource));
            } catch (ValidationException e) {
                // do nothing
                log.warn("Ignoring ValidationException: " + e.getMessage());
            }
        }

        return mappedPaymentTransactions;
    }

    default ArchivedTransactionModel mapPaymentTransactionResourceToDomain(PaymentTransactionResource transaction) {
        if(transaction == null)
            return null;
        PaymentModel mappedPayment;
        if (transaction instanceof CreditCardDepositResource) {
            mappedPayment = mapCreditCardDepositResourceToPaymentTransaction((CreditCardDepositResource) transaction);
            mappedPayment.setPayment( mapCreditCardDepositResourceToPayment(((CreditCardDepositResource) transaction).getCreditCardAuthTransaction(), PaymentDepositType.DEPOSIT) );
        } else if (transaction instanceof CreditCardConditionalDepositResource) {
            mappedPayment = mapCreditCardConditionalDepositResourceToPaymentTransaction((CreditCardConditionalDepositResource) transaction);
            PaymentInfoModel payment = mapCreditCardConditionalDepositResourceToPayment((CreditCardConditionalDepositResource) transaction, PaymentDepositType.CONDITIONAL_DEPOSIT);
            mappedPayment.setPayment(payment);
        } else if (transaction instanceof EFTDepositResource) {
            mappedPayment = mapEFTDepositResourceToPaymentTransaction((EFTDepositResource) transaction);
            mappedPayment.setPayment( mapEFTDepositResourceToPayment((EFTDepositResource) transaction, PaymentDepositType.DEPOSIT));
        } else if (transaction instanceof EFTConditionalDepositResource) {
            mappedPayment = mapEFTConditionalDepositResourceToPaymentTransaction((EFTConditionalDepositResource) transaction);
            mappedPayment.setPayment( mapEFTConditionalDepositResourceToPayment((EFTConditionalDepositResource) transaction, PaymentDepositType.CONDITIONAL_DEPOSIT));
        } else if (transaction instanceof GenericConditionalDepositResource) {
            mappedPayment = mapGenericConditionalDepositResourceToPaymentTransaction((GenericConditionalDepositResource) transaction);
            mappedPayment.setPayment( mapGenericConditionalDepositResourceToPayment(((GenericConditionalDepositResource) transaction), PaymentDepositType.DEPOSIT) );
        } else {
            throw new ValidationException("Deposit type " + transaction.getClass().getSimpleName() + " not supported!");
        }

        ArchivedTransactionModel archivedMappedTransaction = new ArchivedTransactionModel();
        archivedMappedTransaction.setPaymentTransaction(mappedPayment);
        archivedMappedTransaction.setRefunds(mapRefundRequestResourcesToDomainRefundList((transaction.getRefunds())));
        archivedMappedTransaction.setRefundsByRefundRequestId(mapRefundRequestResourcesToDomainRefundMap(transaction.getRefunds()));
        archivedMappedTransaction.setReturns(mapReturnRecordResourceToDomain(transaction.getReturnResource()));
        archivedMappedTransaction.setChargebacks(mapChargebackRecordResourcesToModelList(transaction.getChargebacks()));
        archivedMappedTransaction.setMisappliedPayments(mapMisappliedPaymentRequestResourcesToModelList(transaction.getMisappliedPayments()));
        ArchivedPaymentExceptions archivedPaymentExceptions = new ArchivedPaymentExceptions();
        archivedPaymentExceptions.setHasChargebacks(transaction.isHasChargebacks());
        archivedPaymentExceptions.setHasRefunds(transaction.isHasRefunds());
        archivedPaymentExceptions.setHasReturn(transaction.isHasReturn());
        archivedPaymentExceptions.setHasMisapplied(transaction.isHasMisapplied());

        archivedMappedTransaction.setHasArchivedPaymentExceptions(archivedPaymentExceptions);

        return archivedMappedTransaction;
    }

    @Mappings({
            @Mapping(target = "cpsTransId", source = "transactionId"), // paymentTransactionResource
            @Mapping(target = "allocations", source = "paymentAllocations"), // CreditCardDepositResource
            @Mapping(target = "timestamp", source = "receiptTimestamp"), // paymentTransactionResource
            @Mapping(target = "accountHolderName", source = "creditCardAuthTransaction.paymentMethod.cardholderName"), // CreditCardPaymentMethodResource
            @Mapping(target = "originalStatus", source = "status"),
            @Mapping(target = "payment", ignore = true),
            @Mapping(target = "refundable", ignore = true)
    })
    PaymentModel mapCreditCardDepositResourceToPaymentTransaction(CreditCardDepositResource transaction);

    @Mappings({
            @Mapping(target = "cpsTransId", source = "transactionId"), // paymentTransactionResource
            @Mapping(target = "accountHolderName", source = "paymentMethod.cardholderName"), // CreditCardPaymentMethodResource
            @Mapping(target = "allocations", source = "paymentAllocations"), // CreditCardConditionalDepositResource
            @Mapping(target = "timestamp", source = "receiptTimestamp"), // paymentTransactionResource
            @Mapping(target = "originalStatus", source = "status"),
            @Mapping(target = "payment", ignore = true),
            @Mapping(target = "refundable", ignore = true)
    })
    PaymentModel mapCreditCardConditionalDepositResourceToPaymentTransaction(CreditCardConditionalDepositResource transaction);

    @Mappings({
            @Mapping(target = "cpsTransId", source = "transactionId"), // paymentTransactionResource
            @Mapping(target = "allocations", source = "paymentAllocations"), // EFTDepositResource
            @Mapping(target = "timestamp", source = "receiptTimestamp"), // paymentTransactionResource
            @Mapping(target = "originalStatus", source = "status"),
            @Mapping(target = "accountHolderName", ignore = true), // EFTValidationResource
            @Mapping(target = "payment", ignore = true),
            @Mapping(target = "refundable", ignore = true)
    })
    PaymentModel mapEFTDepositResourceToPaymentTransaction(EFTDepositResource transaction);
    @AfterMapping
    default void afterMapping(@MappingTarget PaymentModel target, EFTDepositResource source) {
        if (source.getEftValidationTxn() == null) return;
        EFTPaymentMethodResource paymentMethodResource = source.getEftValidationTxn().getPaymentMethod();

        if (!(paymentMethodResource instanceof EFTPaymentMethodInstanceResource))
            return;

        EFTPaymentMethodInstanceResource pmInstance = (EFTPaymentMethodInstanceResource) paymentMethodResource;

        NamePartsModel name = mapStringToNameParts(pmInstance.getAccountHolderName());
        target.setAccountHolderName(name);
    }

    @Mappings({
            @Mapping(target = "cpsTransId", source = "transactionId"), // paymentTransactionResource
            @Mapping(target = "allocations", source = "paymentAllocations"), // EFTConditionalDepositResource
            @Mapping(target = "timestamp", source = "receiptTimestamp"), // paymentTransactionResource
            @Mapping(target = "originalStatus", source = "status"),
            @Mapping(target = "accountHolderName", ignore = true), // EFTValidationResource
            @Mapping(target = "payment", ignore = true),
            @Mapping(target = "refundable", ignore = true)
    })
    PaymentModel mapEFTConditionalDepositResourceToPaymentTransaction(EFTConditionalDepositResource transaction);
    @AfterMapping
    default void afterMapping(@MappingTarget PaymentModel target, EFTConditionalDepositResource source) {
        if (!(source.getPaymentMethod() instanceof EFTPaymentMethodInstanceResource))
            return;

        NamePartsModel name = mapStringToNameParts(((EFTPaymentMethodInstanceResource) source.getPaymentMethod()).getAccountHolderName());
        target.setAccountHolderName(name);
    }

    @Mappings({
            @Mapping(target = "cpsTransId", source = "transactionId"),
            @Mapping(target = "allocations", source = "paymentAllocations"),
            @Mapping(target = "timestamp", source = "receiptTimestamp"),
            @Mapping(target = "originalStatus", source = "status"),
            @Mapping(target = "payment", ignore = true),
            @Mapping(target = "refundable", ignore = true)
    })
    PaymentModel mapGenericConditionalDepositResourceToPaymentTransaction(GenericConditionalDepositResource transaction);

    default PaymentInfoModel mapGenericConditionalDepositResourceToPayment(GenericConditionalDepositResource resource, PaymentDepositType depositType) {
        PaymentInfoModel paymentInfo = new PaymentInfoModel();
        paymentInfo.setSpmId(Optional.ofNullable(resource.getPaymentMethod()).map(GenericPaymentMethodRefResource::getPaymentMethodId).orElse(null));
        paymentInfo.setChannel(resource.getChannel());

        paymentInfo.setPaymentDepositType(depositType);
        paymentInfo.setPaymentMethodIdentifier(PaymentMethodIdentifier.GENERIC);

        return paymentInfo;
    }

    default PaymentInfoModel mapCreditCardDepositResourceToPayment(CreditCardAuthorizationResource resource, PaymentDepositType depositType) {
        PaymentInfoModel paymentInfo = new PaymentInfoModel();
        paymentInfo.setSpmId(resource.getPaymentMethod().getPaymentMethodId());
        paymentInfo.setChannel(resource.getChannel());
        paymentInfo.setResult(PaymentTransactionResultModel.fromResource(resource.getResult()));

        CreditCardModel paymentMethodInfo = new CreditCardModel();
        CreditCardPaymentMethodResource paymentMethodResource = resource.getPaymentMethod();
        paymentMethodInfo.setCardExpDate(mapYearMonthToYearMonthModel(paymentMethodResource.getExpDate()));
        paymentMethodInfo.setCardName(paymentMethodResource.getCardholderName());
        paymentMethodInfo.setCardType(mapCreditCardTypeResourceToDomain(paymentMethodResource.getCardType()));

        // Use billingName as a fallback
        if (isEmpty(paymentMethodInfo.getCardName())) {
            paymentMethodInfo.setCardName(mapNameResourceToString(resource.getBillingName()));
        }

        String masked = resource.getMaskedAccountNumber();
        String lastFour = (!isEmpty(masked) && masked.length() >= 4) ? masked.substring(masked.length() - 4) : masked;
        paymentMethodInfo.setCardLastFour(lastFour);

        CreditCardAuthorizationResultResource creditCardAuthorizationResultResource = resource.getResult();

        CreditCardAuthModel creditCardAuth = new CreditCardAuthModel();
        creditCardAuth.setAuthTransId(creditCardAuthorizationResultResource.getTransactionId());
        creditCardAuth.setAuthToken(creditCardAuthorizationResultResource.getToken());
        creditCardAuth.setAuthCode(creditCardAuthorizationResultResource.getAuthCode());
        creditCardAuth.setResponseCode(mapTransactionResponseCodeResourceToDomain(creditCardAuthorizationResultResource.getResponseCode()));
        creditCardAuth.setAVSResponseCode(mapAvsResponseCodeResourceToDomain(creditCardAuthorizationResultResource.getAvsResponseCode()));
        creditCardAuth.setCVVResponseCode(mapCvvResponseCodeResourceToDomain(creditCardAuthorizationResultResource.getCvvResponseCode()));

        paymentMethodInfo.setCardAuth(creditCardAuth);

        paymentInfo.setPaymentDepositType(depositType);
        paymentInfo.setPaymentMethodIdentifier(PaymentMethodIdentifier.CC);
        paymentInfo.setPaymentMethodInfo(paymentMethodInfo);

        return paymentInfo;
    }

    default PaymentInfoModel mapCreditCardConditionalDepositResourceToPayment(CreditCardConditionalDepositResource resource, PaymentDepositType depositType) {
        CreditCardPaymentMethodResource creditCardPaymentMethodResource = resource.getPaymentMethod();

        PaymentInfoModel paymentInfo = new PaymentInfoModel();
        paymentInfo.setSpmId(resource.getPaymentMethod().getPaymentMethodId());
        paymentInfo.setChannel(resource.getChannel());
        paymentInfo.setResult(PaymentTransactionResultModel.fromResource(resource.getResult()));

        CreditCardModel paymentMethodInfo = new CreditCardModel();
        paymentMethodInfo.setCardName(creditCardPaymentMethodResource.getCardholderName());
        paymentMethodInfo.setCardType(mapCreditCardTypeResourceToDomain(creditCardPaymentMethodResource.getCardType()));
        paymentMethodInfo.setCardExpDate(mapYearMonthToYearMonthModel(creditCardPaymentMethodResource.getExpDate()));

        String masked = resource.getMaskedAccountNumber();
        String lastFour = (!isEmpty(masked) && masked.length() >= 4) ? masked.substring(masked.length() - 4) : masked;
        paymentMethodInfo.setCardLastFour(lastFour);

        CreditCardConditionalDepositResultResource creditCardConditionalDepositResultResource = resource.getResult();

        CreditCardAuthModel creditCardAuth = new CreditCardAuthModel();
        creditCardAuth.setAuthTransId(creditCardConditionalDepositResultResource.getTransactionId());
        creditCardAuth.setAuthToken(creditCardConditionalDepositResultResource.getToken());
        creditCardAuth.setAuthCode(creditCardConditionalDepositResultResource.getAuthCode());
        creditCardAuth.setResponseCode(mapTransactionResponseCodeResourceToDomain(creditCardConditionalDepositResultResource.getResponseCode()));
        creditCardAuth.setAVSResponseCode(AVSResponseCode.NOT_PERFORMED);
        creditCardAuth.setCVVResponseCode(CVVResponseCode.NOT_PERFORMED);

        paymentMethodInfo.setCardAuth(creditCardAuth);

        paymentInfo.setPaymentDepositType(depositType);
        paymentInfo.setPaymentMethodIdentifier(PaymentMethodIdentifier.CC);
        paymentInfo.setPaymentMethodInfo(paymentMethodInfo);

        return paymentInfo;
    }

    @Mappings({
            @Mapping(target = "EFTReturn", ignore = true)
    })
    ElectronicFundsTransferModel mapEFTPaymentMethodResourceToPayment(EFTPaymentMethodInstanceResource resource);

    default PaymentInfoModel mapEFTDepositResourceToPayment(EFTDepositResource resource, PaymentDepositType depositType) {
        PaymentInfoModel paymentInfo = new PaymentInfoModel();
        paymentInfo.setSpmId(resource.getPaymentMethod().getPaymentMethodId());
        paymentInfo.setChannel(resource.getChannel());
        paymentInfo.setResult(PaymentTransactionResultModel.fromResource(resource.getResult()));

        ElectronicFundsTransferModel paymentMethodInfo = new ElectronicFundsTransferModel();
        paymentMethodInfo.setAccountHolderName(mapNameResourceToString(resource.getEftValidationTxn().getBillingName()));

        String masked = "";
        if (!isEmpty(resource.getMaskedAccountNumber())) {
            masked = resource.getMaskedAccountNumber();
        } else if (!isEmpty(resource.getEftValidationTxn().getMaskedAccountNumber())) {
            masked = resource.getEftValidationTxn().getMaskedAccountNumber();
        }

        String lastFour = (!isEmpty(masked) && masked.length() >= 4) ? masked.substring(masked.length() - 4) : masked;
        paymentMethodInfo.setMaskedAccountNumber(lastFour);

        paymentMethodInfo.setResponseCode(EFTResponseCode.PASS);

        paymentInfo.setPaymentDepositType(depositType);
        paymentInfo.setPaymentMethodIdentifier(PaymentMethodIdentifier.EFT);
        paymentInfo.setPaymentMethodInfo(paymentMethodInfo);

        if (!(resource.getPaymentMethod() instanceof EFTPaymentMethodInstanceResource))
            return paymentInfo;

        EFTPaymentMethodInstanceResource pmResource = (EFTPaymentMethodInstanceResource) resource.getPaymentMethod();
        paymentMethodInfo.setAccountHolderName(pmResource.getAccountHolderName());
        paymentMethodInfo.setRoutingNumber(pmResource.getRoutingNumber());
        paymentMethodInfo.setAccountNumber(resource.getEftValidationTxn().getPaymentMethod().getAccountNumber());

        return paymentInfo;
    }

    default PaymentInfoModel mapEFTConditionalDepositResourceToPayment(EFTConditionalDepositResource resource, PaymentDepositType depositType) {
        PaymentInfoModel paymentInfo = new PaymentInfoModel();
        paymentInfo.setSpmId(resource.getPaymentMethod().getPaymentMethodId());
        paymentInfo.setChannel(resource.getChannel());
        paymentInfo.setResult(PaymentTransactionResultModel.fromResource(resource.getResult()));

        ElectronicFundsTransferModel paymentMethodInfo = new ElectronicFundsTransferModel();

        String masked = "";
        if (!isEmpty(resource.getMaskedAccountNumber())) {
            masked = resource.getMaskedAccountNumber();
        } else if (!isEmpty(resource.getPaymentMethod().getAccountNumber())) {
            masked = resource.getPaymentMethod().getAccountNumber();
        }

        String lastFour = (!isEmpty(masked) && masked.length() >= 4) ? masked.substring(masked.length() - 4) : masked;

        paymentMethodInfo.setMaskedAccountNumber(lastFour);
        if (!isEmpty(resource.getPaymentMethod().getAccountNumber())) {
            paymentMethodInfo.setAccountNumber(resource.getPaymentMethod().getAccountNumber());
        } else {
            paymentMethodInfo.setAccountNumber(masked);
        }

        paymentMethodInfo.setResponseCode(EFTResponseCode.PASS);
        paymentInfo.setPaymentDepositType(depositType);
        paymentInfo.setPaymentMethodIdentifier(PaymentMethodIdentifier.EFT);
        paymentInfo.setPaymentMethodInfo(paymentMethodInfo);

        if (!(resource.getPaymentMethod() instanceof EFTPaymentMethodInstanceResource))
            return paymentInfo;

        EFTPaymentMethodInstanceResource pmResource = (EFTPaymentMethodInstanceResource) resource.getPaymentMethod();
        paymentMethodInfo.setAccountHolderName(pmResource.getAccountHolderName());
        paymentMethodInfo.setRoutingNumber(pmResource.getRoutingNumber());


        return paymentInfo;
    }


    default YearMonthModel mapYearMonthToYearMonthModel(YearMonth yearMonth) {
        if (yearMonth != null) {
            YearMonthModel ymModel = new YearMonthModel();
            ymModel.setYear(yearMonth.getYear());
            ymModel.setMonth(yearMonth.getMonthValue());
            return ymModel;
        } else {
            return null;
        }
    }

    CVVResponseCode mapCvvResponseCodeResourceToDomain(CVVResponseCodeResource cvvResponseCodeResource);
    AVSResponseCode mapAvsResponseCodeResourceToDomain(AVSResponseCodeResource avsResponseCodeResource);
    CCResponseCode mapTransactionResponseCodeResourceToDomain(TransactionResponseCodeResource transactionResponseCodeResource);
    CCType mapCreditCardTypeResourceToDomain(CreditCardTypeResource creditCardTypeResource);
    PaymentTransactionStatus mapOriginalPaymentTransactionResourceToDomain(PaymentTransactionStatusResource resource);


    default List<AllocationModel> mapPaymentAllocationResourceListToDomain(List<PaymentAllocationResource> paymentAllocationResourceList) {
        List<AllocationModel> allocations = new ArrayList<>();

        if (paymentAllocationResourceList != null) {
            for (PaymentAllocationResource paymentAllocationResource : paymentAllocationResourceList) {
                AllocationModel allocation = new AllocationModel();

                allocation.setBan(paymentAllocationResource.getBillingAccountNumber());
                allocation.setBillerInstanceId(paymentAllocationResource.getBillerInstance());
                allocation.setScDivId(paymentAllocationResource.getSpectrumCoreDivisionId());
                allocation.setAmount(paymentAllocationResource.getAmount());
                allocation.setOriginalAmount(paymentAllocationResource.getOriginalAmount());

                allocations.add(allocation);
            }
        }

        return allocations;
    }

    default TransactionStatus mapPaymentTransactionStatusResourceToDomain(PaymentTransactionStatusResource paymentTransactionStatusResource) {
        if (paymentTransactionStatusResource == PaymentTransactionStatusResource.COMPLETE) {
            return TransactionStatus.COMPLETE;
        }
        if (paymentTransactionStatusResource == PaymentTransactionStatusResource.COMPLETE_ERROR) {
            return TransactionStatus.COMPLETE_ERROR;
        }
        if (paymentTransactionStatusResource == PaymentTransactionStatusResource.CANCELLED) {
            return TransactionStatus.CANCELLED;
        }
        return TransactionStatus.INCOMPLETE;
    }

    default String mapNameResourceToString(NameResource nameResource) {
        if (isEmpty(nameResource)) {
            return "";
        }
        return nameResource.getFirst() + " " + nameResource.getLast();
    }

    default NamePartsModel mapNameResourceToNameParts(NameResource nameResource) {
        NamePartsModel nameParts = new NamePartsModel();
        nameParts.setCombinedName(nameResource.getFirst() + " " + nameResource.getLast());
        nameParts.setForename(nameResource.getFirst());
        nameParts.setSurname(nameResource.getLast());

        return nameParts;
    }

    default NamePartsModel mapStringToNameParts(String name) {
        NamePartsModel nameParts = new NamePartsModel();
        nameParts.setCombinedName(name);
        nameParts.setForename("");
        nameParts.setSurname("");

        return nameParts;
    }

    /* Helper methods for Mapper */
    default OffsetDateTime fromInstant(Instant instant) {
        return instant == null ? null : OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
    default Instant toInstant(OffsetDateTime offsetDateTime) {
        return offsetDateTime == null ? null : offsetDateTime.toInstant();
    }

    default List<ArchivedRefundModel> mapRefundRequestResourcesToDomainRefundList(List<RefundRequestResource> refundRequestResources) {
        List<ArchivedRefundModel> refunds = new ArrayList<>();
        if (refundRequestResources == null) {
            return refunds;
        }

        for (RefundRequestResource refundRequestResource : refundRequestResources) {
            ArchivedRefundModel refund = mapRefundRequestResourceToDomainRefund(refundRequestResource);
            refund.setTransactionId(refundRequestResource.getOriginalDepositTransactionId());
            refunds.add(refund);
        }

        return refunds;
    }
    default Map<String, ArchivedRefundModel>  mapRefundRequestResourcesToDomainRefundMap(List<RefundRequestResource> refundRequestResources){
        Map<String, ArchivedRefundModel>  refunds = new  HashMap<>();
        if (refundRequestResources == null) {
            return refunds;
        }
        for (RefundRequestResource refundRequestResource : refundRequestResources) {
            ArchivedRefundModel refund = mapRefundRequestResourceToDomainRefund(refundRequestResource);
            refund.setTransactionId(refundRequestResource.getOriginalDepositTransactionId());
            String refundRequestId = refundRequestResource.getRefundRequestId();
            if (refundRequestId != null) {
                refunds.put(refundRequestId, refund);
            }
        }
        return refunds;

    }
    @InheritInverseConfiguration
    @Mappings({
            @Mapping(target = "timestamp", source = "createdAt"),
            @Mapping(target = "transactionId", source = "originalDepositTransactionId"),
            @Mapping(target = "originalTransId", source = "originalDepositTransactionId"),
            @Mapping(target = "allocations", source = "paymentAllocations"),
            @Mapping(target = "exceptions", ignore = true),
            @Mapping(target = "rejections", ignore = true)
    })
    ArchivedRefundModel mapRefundRequestResourceToDomainRefund(RefundRequestResource refundRequest);

    @AfterMapping
    default void afterMapping(@MappingTarget ArchivedRefundModel refundModel, RefundRequestResource refundRequest){
        List<RefundExceptionModel> exceptions = mapRefundAttemptResourcesToRefundExceptionModels(refundRequest.getRefundAttempts());
        if (!isEmpty(exceptions)) {
            exceptions.forEach(e -> e.setRefundExceptionHandled(refundRequest.getResolved()));
            refundModel.setExceptions(exceptions);
        }

        List<AllocationModel> allocations = new ArrayList<>();

        for (com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.PaymentAllocationResource pymtAlloc: refundRequest.getPaymentAllocations()) {
            AllocationModel allocation = new AllocationModel();
            allocation.setBan(pymtAlloc.getBillingAccountNumber());
            allocation.setScDivId(pymtAlloc.getSpectrumCoreDivisionId());
            allocation.setOriginalAmount(pymtAlloc.getOriginalAmount());
            allocation.setAmount(pymtAlloc.getAmount());
            allocation.setBillerInstanceId(pymtAlloc.getBillerInstance());
            allocation.setAdjustmentType(AdjustmentType.REFUND);
            allocation.setReversals(mapAllocationReversalResourceListToAllocationReversalModelList(pymtAlloc.getReversals()));
            allocations.add(allocation);
        }

        refundModel.setAllocations(allocations);

    }
    default List<RefundExceptionModel> mapRefundAttemptResourcesToRefundExceptionModels(List<RefundAttemptResource> refundAttemptResources) {
        if (refundAttemptResources == null) return null;
        return refundAttemptResources.stream().map(this::mapRefundAttemptResourceToRefundExceptionModel).filter(Objects::nonNull).collect(Collectors.toList());
    }

    default RefundExceptionModel mapRefundAttemptResourceToRefundExceptionModel(RefundAttemptResource resource) {
        if (resource == null || resource.getStatus() != RefundAttemptStatusResource.COMPLETE_ERROR) {
            return null;
        }

        RefundExceptionModel refundExceptionModel = new RefundExceptionModel();

        // FIXME refundExceptionModel.setRefundExceptionCode(Integer.parseInt(resource.getFailureReasonCode()));
        refundExceptionModel.setRefundExceptionCode(RefundExceptionCode.EFT_ACCOUNT_CLOSED);
        refundExceptionModel.setRefundExceptionId(resource.getRefundTransactionId());
        // TODO FIx the time stamp
        refundExceptionModel.setRefundAttemptSubmissionTimestamp((resource.getSubmittedTimestamp()).toInstant());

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
    RefundExceptionSource mapRefundFailureSourceResourceToDomain(RefundFailureSourceResource refundFailureSourceResource);

    @Mappings({
            @Mapping(target = "ban", source = "billingAccountNumber"),
            @Mapping(target = "scDivId", source = "spectrumCoreDivisionId"),
            @Mapping(target = "billerInstanceId", source = "billerInstance"),
            @Mapping(target = "billerNotifications" , ignore = true)
    })
    AllocationModel mapAllocationResourceToDomain(PaymentAllocationResource resource);

    default List<AllocationReversalModel> mapAllocationReversalResourceListToAllocationReversalModelList(List<AllocationReversalResource>  reversalResources){
        if (reversalResources == null) {
            return null;
        }

        List<AllocationReversalModel> models = new ArrayList<>();
        for (AllocationReversalResource resource : reversalResources) {
            models.add(this.mapAllocationReversalResourceToAllocationReversalModel(resource));
        }

        return models;
    }
    @Mappings({
            @Mapping(target = "timestamp", source = "createdAt")
    })
    AllocationReversalModel mapAllocationReversalResourceToAllocationReversalModel(AllocationReversalResource reversalResource);
    BasicUserModel mapUserResourceToBasicUserModel(UserResource userResource);
    default List<CreditCardChargebackModel> mapChargebackRecordResourcesToModelList(List<ChargebackRecordResource> resources) {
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
            @Mapping(target = "originalTransId", source = "depositTransactionId"),
            @Mapping(target = "originalTransDate", source = "originalTransactionDate"),
            @Mapping(target = "originalTransAmount", source = "originalTransactionAmount"),
            @Mapping(target = "cardType", source = "cardType"),
            @Mapping(target = "cardToken", source = "token"),
            @Mapping(target = "inquiry", source = "inquiry"),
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

    @AfterMapping
    default void afterMappingChargebackRecordResourceToDomain(@MappingTarget CreditCardChargebackModel target,
                                                              ChargebackRecordResource source){
        List<AllocationModel> allocations = new ArrayList<>();

        for (com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.PaymentAllocationResource pymtAlloc: source.getPaymentAllocations()) {
            AllocationModel allocation = new AllocationModel();
            allocation.setBan(pymtAlloc.getBillingAccountNumber());
            allocation.setScDivId(pymtAlloc.getSpectrumCoreDivisionId());
            allocation.setOriginalAmount(pymtAlloc.getOriginalAmount());
            allocation.setAmount(pymtAlloc.getAmount());
            allocation.setAdjustmentType(AdjustmentType.CHARGEBACK);

            allocations.add(allocation);
        }
        target.setAllocations(allocations);

        List<CreditCardChargebackEventModel> eventModels = new ArrayList<>();

        for(ChargebackEventResource event: source.getChargebackEvents()){
            CreditCardChargebackEventModel eventModel = new CreditCardChargebackEventModel();

            eventModel.setChargebackEventType(ChargebackEventType.valueOf(event.getEventType().toString()));
            eventModel.setChargebackEventTimestamp(event.getTimestamp());

            eventModels.add(eventModel);
        }

        target.setEvents(eventModels);
    }

    @InheritInverseConfiguration
    @Mappings({
            @Mapping(target = "chargebackStatus", ignore = true),
            @Mapping(target = "cardType", ignore = true),
    })
    ChargebackRecordResource mapChargebackModelToResource(CreditCardChargebackModel chargeback);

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

    @Mappings({
            @Mapping(target = "allocations", source = "paymentAllocations"),
            @Mapping(target = "originalTransId", source = "originalDepositTransactionId"),
    })
    MisappliedPaymentRequestModel mapMisappliedPaymentRequestResourceToDomain(MisappliedPaymentRequestResource source);

    @AfterMapping
    default void afterMappingMisappliedPaymentRequestResourceToDomain(@MappingTarget MisappliedPaymentRequestModel target,
                                                                      MisappliedPaymentRequestResource source){
        List<AllocationModel> allocations = new ArrayList<>();

        for (com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.PaymentAllocationResource pymtAlloc: source.getPaymentAllocations()) {
            AllocationModel allocation = new AllocationModel();
            allocation.setBan(pymtAlloc.getBillingAccountNumber());
            allocation.setScDivId(pymtAlloc.getSpectrumCoreDivisionId());
            allocation.setOriginalAmount(pymtAlloc.getOriginalAmount());
            allocation.setAmount(pymtAlloc.getAmount());
            allocation.setAdjustmentType(AdjustmentType.MISAPPLIED_PAYMENT);

            allocations.add(allocation);
        }
        target.setAllocations(allocations);
    }

    default List<MisappliedPaymentRequestModel> mapMisappliedPaymentRequestResourcesToModelList(List<MisappliedPaymentRequestResource> resources) {
        if (resources == null) {
            return null;
        }

        List<MisappliedPaymentRequestModel> models = new ArrayList<>();
        for (MisappliedPaymentRequestResource resource : resources) {
            models.add(this.mapMisappliedPaymentRequestResourceToDomain(resource));
        }

        return models;
    }

    @Mappings({
            @Mapping(target = "originalTransId", source = "originalDepositTransactionId"),
            @Mapping(target = "returnTimestamp", source = "ecpReturnDate"),
            @Mapping(target = "forteReturnTimestamp", source = "forteReturnDate"),
            @Mapping(target = "returnAmount", source = "returnAmountDue"),
            @Mapping(target = "returnAmountCollected", source = "returnAmountCollected"),
            @Mapping(target = "returnFee", source = "feeAmountDue"),
            @Mapping(target = "returnFeeCollected", source = "feeAmountCollected"),
            @Mapping(target = "returnReasonCode", source = "reasonCode"),
            @Mapping(target = "exception", ignore = true)
    })
    ElectronicFundsTransferReturnModel mapReturnRecordResourceToDomain(ReturnRecordResource resource);

    @AfterMapping
    default void afterMappingReturnRecordResourceToDomain(@MappingTarget ElectronicFundsTransferReturnModel target,
                                                          ReturnRecordResource source){
        List<AllocationModel> allocations = new ArrayList<>();

        for (com.charter.payment.creditservices.ui.backend.bl.service.client.creditservices.query.resources.PaymentAllocationResource pymtAlloc: source.getPaymentAllocations()) {
            AllocationModel allocation = new AllocationModel();
            allocation.setBan(pymtAlloc.getBillingAccountNumber());
            allocation.setScDivId(pymtAlloc.getSpectrumCoreDivisionId());
            allocation.setOriginalAmount(pymtAlloc.getOriginalAmount());
            allocation.setAmount(pymtAlloc.getAmount());
            allocation.setAdjustmentType(AdjustmentType.RETURN);

            allocations.add(allocation);
        }

        target.setAllocations(allocations);
    }

    default Instant localDateToInstant(LocalDate localDate) {
        return localDate == null ? null : localDate.atStartOfDay().toInstant(ZoneOffset.UTC);
    }

    default LocalDate localDateToInstant(Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalDate();
    }

}
