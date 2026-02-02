package com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.mapper;

import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.*;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.*;
import org.mapstruct.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.springframework.util.ObjectUtils.isEmpty;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface CreditServicesTransactionQueryMapper {
    Logger log = LoggerFactory.getLogger(CreditServicesTransactionQueryMapper.class);

    default List<TransactionModel> mapPaymentTransactionResourceListToDomain(List<PaymentTransactionResource> transactions) {
        if (transactions == null) return null;

        List<TransactionModel> mappedPaymentTransactions = new ArrayList<>();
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

    default TransactionModel mapPaymentTransactionResourceToDomain(PaymentTransactionResource transaction) {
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
        } else {
            throw new ValidationException("Deposit type " + transaction.getClass().getSimpleName() + " not supported!");
        }
        TransactionModel mappedTransaction = new TransactionModel();
        mappedTransaction.setPaymentTransaction(mappedPayment);
        mappedTransaction.setRefunds(new HashMap<>());

        return mappedTransaction;
    }

    @Mappings({
            @Mapping(target = "cpsTransId", source = "transactionId"), // paymentTransactionResource
            @Mapping(target = "allocations", source = "paymentAllocations"), // CreditCardDepositResource
            @Mapping(target = "timestamp", source = "receiptTimestamp"), // paymentTransactionResource
            @Mapping(target = "accountHolderName", source = "creditCardAuthTransaction.paymentMethod.cardholderName"), // CreditCardPaymentMethodResource
            @Mapping(target = "paymentOrigin", source = "creditCardAuthTransaction.paymentOrigin"),
            @Mapping(target = "payment", ignore = true),
            @Mapping(target = "refundable", ignore = true)
    })
    PaymentModel mapCreditCardDepositResourceToPaymentTransaction(CreditCardDepositResource transaction);

    @Mappings({
            @Mapping(target = "cpsTransId", source = "transactionId"), // paymentTransactionResource
            @Mapping(target = "accountHolderName", source = "paymentMethod.cardholderName"), // CreditCardPaymentMethodResource
            @Mapping(target = "allocations", source = "paymentAllocations"), // CreditCardConditionalDepositResource
            @Mapping(target = "timestamp", source = "receiptTimestamp"), // paymentTransactionResource
            @Mapping(target = "paymentOrigin", source = "paymentOrigin"),
            @Mapping(target = "payment", ignore = true),
            @Mapping(target = "refundable", ignore = true)
    })
    PaymentModel mapCreditCardConditionalDepositResourceToPaymentTransaction(CreditCardConditionalDepositResource transaction);

    @Mappings({
            @Mapping(target = "cpsTransId", source = "transactionId"), // paymentTransactionResource
            @Mapping(target = "allocations", source = "paymentAllocations"), // EFTDepositResource
            @Mapping(target = "timestamp", source = "receiptTimestamp"), // paymentTransactionResource
            @Mapping(target = "accountHolderName", ignore = true), // EFTValidationResource
            @Mapping(target = "paymentOrigin", source = "eftValidationTxn.paymentOrigin"),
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
            @Mapping(target = "accountHolderName", ignore = true), // EFTValidationResource
            @Mapping(target = "paymentOrigin", source = "paymentOrigin"),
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
            @Mapping(target = "paymentOrigin", source = "paymentOrigin"),
            @Mapping(target = "payment", ignore = true),
            @Mapping(target = "refundable", ignore = true)
    })
    PaymentModel mapGenericConditionalDepositResourceToPaymentTransaction(GenericConditionalDepositResource transaction);

    default PaymentInfoModel mapCreditCardDepositResourceToPayment(CreditCardAuthorizationResource resource, PaymentDepositType depositType) {
        PaymentInfoModel paymentInfo = new PaymentInfoModel();
        paymentInfo.setSpmId(resource.getPaymentMethod().getPaymentMethodId());
        paymentInfo.setChannel(resource.getChannel());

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
        creditCardAuth.setProviderIndicatedPrepaid(Boolean.TRUE.equals(creditCardAuthorizationResultResource.getProviderIndicatedPrepaid()));
        creditCardAuth.setReloadableCard(Boolean.TRUE.equals(creditCardAuthorizationResultResource.getReloadableCard()));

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

        CreditCardModel paymentMethodInfo = new CreditCardModel();
        paymentMethodInfo.setCardName(creditCardPaymentMethodResource.getCardholderName());
        paymentMethodInfo.setCardType(mapCreditCardTypeResourceToDomain(creditCardPaymentMethodResource.getCardType()));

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
        creditCardAuth.setProviderIndicatedPrepaid(Boolean.TRUE.equals(creditCardConditionalDepositResultResource.getProviderIndicatedPrepaid()));
        creditCardAuth.setReloadableCard(Boolean.TRUE.equals(creditCardConditionalDepositResultResource.getReloadableCard()));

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

        ElectronicFundsTransferModel paymentMethodInfo = new ElectronicFundsTransferModel();
        paymentMethodInfo.setAccountHolderName(mapNameResourceToString(resource.getEftValidationTxn().getBillingName()));
        paymentMethodInfo.setRoutingNumber("UNKNOWN");

        String masked = "";
        if (!isEmpty(resource.getMaskedAccountNumber())) {
            masked = resource.getMaskedAccountNumber();
        } else if (!isEmpty(resource.getEftValidationTxn().getMaskedAccountNumber())) {
            masked = resource.getEftValidationTxn().getMaskedAccountNumber();
        }

        String lastFour = (!isEmpty(masked) && masked.length() >= 4) ? masked.substring(masked.length() - 4) : padAccountNumber(masked);
        paymentMethodInfo.setMaskedAccountNumber(lastFour);
        paymentMethodInfo.setAccountNumber(masked);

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

        ElectronicFundsTransferModel paymentMethodInfo = new ElectronicFundsTransferModel();
        paymentMethodInfo.setAccountHolderName("");
        paymentMethodInfo.setRoutingNumber("UNKNOWN");

        String masked = resource.getMaskedAccountNumber();
        String lastFour = (!isEmpty(masked) && masked.length() >= 4) ? masked.substring(masked.length() - 4) : padAccountNumber(masked);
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
        paymentMethodInfo.setAccountNumber(pmResource.getAccountNumber());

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

    CVVResponseCode mapCvvResponseCodeResourceToDomain(com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.CVVResponseCodeResource cvvResponseCodeResource);
    AVSResponseCode mapAvsResponseCodeResourceToDomain(com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.AVSResponseCodeResource avsResponseCodeResource);
    CCResponseCode mapTransactionResponseCodeResourceToDomain(TransactionResponseCodeResource transactionResponseCodeResource);
    CCType mapCreditCardTypeResourceToDomain(CreditCardTypeResource creditCardTypeResource);

    default List<AllocationModel> mapPaymentAllocationResourceListToDomain(List<PaymentAllocationResource> paymentAllocationResourceList) {
        List<AllocationModel> allocations = new ArrayList<>();

        for (PaymentAllocationResource paymentAllocationResource : paymentAllocationResourceList) {
            AllocationModel allocation = new AllocationModel();

            allocation.setBan(paymentAllocationResource.getBillingAccountNumber());
            allocation.setBillerInstanceId(paymentAllocationResource.getBillerInstance());
            allocation.setScDivId(paymentAllocationResource.getSpectrumCoreDivisionId());
            allocation.setAmount(paymentAllocationResource.getAmount());
            allocation.setOriginalAmount(paymentAllocationResource.getOriginalAmount());

            allocations.add(allocation);
        }

        return allocations;
    }

    default TransactionStatus mapPaymentTransactionStatusResourceToDomain(PaymentTransactionStatusResource paymentTransactionStatusResource) {
        if (paymentTransactionStatusResource == PaymentTransactionStatusResource.COMPLETE) {
            return TransactionStatus.COMPLETE;
        }
        throw new ValidationException("Received incomplete transaction from Transaction Query API.");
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

    private String padAccountNumber(String accountNumber) {
        if(isEmpty(accountNumber))
        {
            return null;
        }
        return String.format("%04d", Integer.parseInt(accountNumber));
    }
}
