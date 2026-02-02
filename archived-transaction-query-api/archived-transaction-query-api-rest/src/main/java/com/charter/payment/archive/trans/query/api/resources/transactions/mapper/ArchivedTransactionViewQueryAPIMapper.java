package com.charter.payment.archive.trans.query.api.resources.transactions.mapper;

import com.charter.payment.archive.persist.domain.views.ArchivedTransaction;
import com.charter.payment.archive.trans.query.api.resources.ResponseCodeResource;
import com.charter.payment.archive.trans.query.api.resources.transactions.*;
import org.mapstruct.*;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;

import static org.apache.kafka.common.requests.FetchMetadata.log;
import static org.springframework.util.ObjectUtils.isEmpty;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR, builder = @Builder(disableBuilder = true))

public interface ArchivedTransactionViewQueryAPIMapper {

    List<PaymentTransactionsListViewResource> mapArchivedTransactionListToPaymentTransactionViewListResource(List<ArchivedTransaction> source);

    @AfterMapping
    default void afterMappingArchivedTransactionList(@MappingTarget List<PaymentTransactionsListViewResource> target, List<ArchivedTransaction> source) {
        Map<String, List<PaymentTransactionsListViewResource>> paymentTransactionViewResourceMap = target.stream().collect(java.util.stream.Collectors.groupingBy(PaymentTransactionsListViewResource::getTransId));
        // traverse the map and update the payment transaction list view resource
        paymentTransactionViewResourceMap.forEach((key, paymentAllocationForTransaction) -> {

            if (paymentAllocationForTransaction.size() > 1) {
                PaymentTransactionsListViewResource paymentTransactionsListViewResourceWithAllocationsCombined = PaymentTransactionsListViewResource.builder()
                        .allocAccountNum(paymentAllocationForTransaction.get(0).getAllocAccountNum())
                        .allocSpcDvsnId(paymentAllocationForTransaction.get(0).getAllocSpcDvsnId())
                        .transId(paymentAllocationForTransaction.get(0).getTransId())
                        .date(paymentAllocationForTransaction.get(0).getDate())
                        .holderName(paymentAllocationForTransaction.get(0).getHolderName())
                        .amount(paymentAllocationForTransaction.stream().map(PaymentTransactionsListViewResource::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add))
                        .paymentType(paymentAllocationForTransaction.get(0).getPaymentType())
                        .lastFour(paymentAllocationForTransaction.get(0).getLastFour())
                        .frequency(paymentAllocationForTransaction.get(0).getFrequency())
                        .allocations(paymentAllocationForTransaction.stream().map(PaymentTransactionsListViewResource::getAllocations).flatMap(List::stream).toList())
                        .status(paymentAllocationForTransaction.get(0).getStatus())
                        .channel(paymentAllocationForTransaction.get(0).getChannel())
                        .misapplied(paymentAllocationForTransaction.get(0).getMisapplied())
                        .chargeback(paymentAllocationForTransaction.get(0).getChargeback())
                        .refund(paymentAllocationForTransaction.get(0).getRefund())
                        .returns(paymentAllocationForTransaction.get(0).getReturns())
                        .pymtMethodType(paymentAllocationForTransaction.get(0).getPymtMethodType())
                        .purgeFlag(paymentAllocationForTransaction.get(0).getPurgeFlag())
                        .build();

                paymentTransactionViewResourceMap.put(key, List.of(paymentTransactionsListViewResourceWithAllocationsCombined));

            }
        });
        target.clear();
        target.addAll(paymentTransactionViewResourceMap.values().stream().flatMap(List::stream).toList());
    }

    @Mapping(target = "frequency", source = "pymtType")
    @Mapping(target = "date", source = "receiptTimestamp")
    @Mapping(target = "paymentType", source = "pymtMethod")
    PaymentTransactionsListViewResource mapArchivedTransactionToPaymentTransactionListViewResource(ArchivedTransaction source);

    @AfterMapping
    default void afterMappingArchivedTransaction(@MappingTarget PaymentTransactionsListViewResource target, ArchivedTransaction source) {
        CustomerIdentityResource customerIdentityResource = new CustomerIdentityResource();
        customerIdentityResource.setBillingAccountNumber(source.getAllocAccountNum());
        customerIdentityResource.setSpectrumCoreDivisionId(source.getAllocSpcDvsnId());
        List<CustomerIdentityResource> customerIdentityResources = List.of(customerIdentityResource);
        target.setAllocations(customerIdentityResources);
        if( MappingConstants.PAYMENT_METHOD_EFT.equals(target.getPaymentType()) ){
            target.setPymtMethodType(MappingConstants.PAYMENT_METHOD_EFT);
        }
    }

    default PaymentAllocationResource mapArchivedTransactionToPaymentAllocationResource(ArchivedTransaction archivedTransaction) {
        return PaymentAllocationResource.builder()
                .billingAccountNumber(archivedTransaction.getAllocAccountNum())
                .spectrumCoreDivisionId(archivedTransaction.getAllocSpcDvsnId())
                .originalAmount(new BigDecimal(archivedTransaction.getItemAmount()))
                .amount(archivedTransaction.getAmount())
                .build();
    }

    default List<PaymentTransactionResource> mapArchivedTransactionListToPaymentTransactionResourceList(List<ArchivedTransaction> sourceList) {

        List<PaymentTransactionResource> resourceList = new ArrayList<>();

        for (ArchivedTransaction source : sourceList) {
            if (source != null) {
                resourceList.add(mapArchivedTransactionToPaymentTransactionResource(source));
            }
        }

        return resourceList;
    }

    default PaymentTransactionResource mapArchivedTransactionToPaymentTransactionResource(ArchivedTransaction source) {
        if (source == null) {
            return null;
        }
        if (MappingConstants.PAYMENT_TYPE_RECURRING.equalsIgnoreCase(source.getPymtType())) {
            if (MappingConstants.PAYMENT_METHOD_CARD.equalsIgnoreCase(source.getPymtMethod())) {
                return mapArchivedRecurringTransactionViewToCreditCardConditionalDepositResource(source);
            } else if (MappingConstants.PAYMENT_METHOD_EFT.equalsIgnoreCase(source.getPymtMethod())) {
                return mapArchivedRecurringTransactionViewToEFTConditionalDepositResource(source);
            } else {
                return mapArchivedRecurringTransactionViewToGenericConditionalDepositResource(source);
            }
        } else {
            if (MappingConstants.PAYMENT_METHOD_CARD.equalsIgnoreCase(source.getPymtMethod())) {
                return mapArchived_FDP_OTP_TransactionViewToCreditCardDepositResource(source);
            } else if (MappingConstants.PAYMENT_METHOD_EFT.equalsIgnoreCase(source.getPymtMethod())) {
                return mapArchived_FDP_OTP_TransactionViewToEFTDepositResource(source);
            } else {
                throw new UnsupportedOperationException("Transaction of type " + source.getClass() + " is not supported!");
            }
        }
    }

    @Mapping(target = "transactionId", source = "transId")
    @Mapping(target = "providerRefTransId", source = "providerRefTxnId")
    @Mapping(target = "paymentType", source = "pymtType")
    @Mapping(target = "refundsPresent", source = "hasRefund")
    @Mapping(target = "returnPresent", source = "hasReturns")
    @Mapping(target = "chargebacksPresent", source = "hasChargeback")
    @Mapping(target = "misappliedPresent", source = "hasMisapplied")
    CreditCardConditionalDepositResource mapArchivedRecurringTransactionViewToCreditCardConditionalDepositResource(ArchivedTransaction source);

    @Mapping(target = "transactionId", source = "transId")
    @Mapping(target = "providerRefTransId", source = "providerRefTxnId")
    @Mapping(target = "paymentType", source = "pymtType")
    @Mapping(target = "refundsPresent", source = "hasRefund")
    @Mapping(target = "returnPresent", source = "hasReturns")
    @Mapping(target = "chargebacksPresent", source = "hasChargeback")
    @Mapping(target = "misappliedPresent", source = "hasMisapplied")
    EFTConditionalDepositResource mapArchivedRecurringTransactionViewToEFTConditionalDepositResource(ArchivedTransaction source);

    @Mapping(target = "transactionId", source = "transId")
    @Mapping(target = "providerRefTransId", source = "providerRefTxnId")
    @Mapping(target = "paymentType", source = "pymtType")
    @Mapping(target = "refundsPresent", source = "hasRefund")
    @Mapping(target = "returnPresent", source = "hasReturns")
    @Mapping(target = "chargebacksPresent", source = "hasChargeback")
    @Mapping(target = "misappliedPresent", source = "hasMisapplied")
    GenericConditionalDepositResource mapArchivedRecurringTransactionViewToGenericConditionalDepositResource(ArchivedTransaction source);

    @Mapping(target = "transactionId", source = "transId")
    @Mapping(target = "providerRefTransId", source = "providerRefTxnId")
    @Mapping(target = "paymentType", source = "pymtType")
    @Mapping(target = "agentAssist",ignore = true)
    @Mapping(target = "refundsPresent", source = "hasRefund")
    @Mapping(target = "returnPresent", source = "hasReturns")
    @Mapping(target = "chargebacksPresent", source = "hasChargeback")
    @Mapping(target = "misappliedPresent", source = "hasMisapplied")
    CreditCardDepositResource mapArchived_FDP_OTP_TransactionViewToCreditCardDepositResource(ArchivedTransaction source);

    @Mapping(target = "transactionId", source = "transId")
    @Mapping(target = "providerRefTransId", source = "providerRefTxnId")
    @Mapping(target = "paymentType", source = "pymtType")
    @Mapping(target = "agentAssist",ignore = true)
    @Mapping(target = "refundsPresent", source = "hasRefund")
    @Mapping(target = "returnPresent", source = "hasReturns")
    @Mapping(target = "chargebacksPresent", source = "hasChargeback")
    @Mapping(target = "misappliedPresent", source = "hasMisapplied")
    EFTDepositResource mapArchived_FDP_OTP_TransactionViewToEFTDepositResource(ArchivedTransaction source);

    @AfterMapping
    default void afterEFTConditionalDepositMapping(@MappingTarget EFTConditionalDepositResource target, ArchivedTransaction source) {
        //  Setting payment Method details
        EFTPaymentMethodInstanceResource pm = new EFTPaymentMethodInstanceResource();
        pm.setPaymentMethodId(String.valueOf(source.getSpmId()));
        pm.setAccountHolderName(source.getHolderName());
        pm.setRoutingNumber(source.getRoutingNumber());
        pm.setAccountNumber(source.getAccountNumber());
        target.setPaymentMethod(pm);
        //Set masked account number
        String accountNumber = source.getAccountNumber();
        target.setMaskedAccountNumber((!isEmpty(accountNumber) && accountNumber.length() >= 4) ? accountNumber.substring(accountNumber.length() - 4) : accountNumber);

        EFTConditionalDepositResultResource result = new EFTConditionalDepositResultResource();
        result.setTransactionId(source.getTransId());
        result.setReasonText(source.getReasonText());
        result.setProviderResponseCode(source.getResponseCode() + "-" + source.getProviderResponseCode());
        target.setResult(result);

        //Setting the customer identity details
        setCustomerIdentityDetails(target, source);

        target.setStatus(determineStatus(source));

        List<PaymentAllocationResource> paymentAllocationResourceList = new ArrayList<>();
        paymentAllocationResourceList.add((PaymentAllocationResource.builder()
                .spectrumCoreDivisionId(source.getAllocSpcDvsnId())
                .billingAccountNumber(source.getAllocAccountNum())
                .subAccountNumber(source.getStatementCode())
                .amount(source.getAmount())
                .originalAmount(source.getAmount()).build()));
        target.setPaymentAllocations(paymentAllocationResourceList);
    }

    @AfterMapping
    default void afterCreditCardConditionalDepositMapping(@MappingTarget CreditCardConditionalDepositResource target, ArchivedTransaction source) {
        //Setting the payment method details
        target.setPaymentMethod(CreditCardPaymentMethodResource.builder()
                .paymentMethodId(String.valueOf(source.getSpmId()))
                .cardholderName(source.getHolderName())
                .cardType(CreditCardTypeResource.fromValue(source.getPymtMethodType()))
                .expDate(
                        ObjectUtils.isEmpty(source.getExpiryYear()) || ObjectUtils.isEmpty(source.getExpiryMonth())
                                ? null
                                : YearMonth.of(Integer.parseInt(source.getExpiryYear()), Integer.parseInt(source.getExpiryMonth()))
                ).build()
        );
        //Setting the customer identity details
        setCustomerIdentityDetails(target, source);

        CreditCardConditionalDepositResultResource result = new CreditCardConditionalDepositResultResource();
        result.setTransactionId(source.getTransId());
        result.setToken(source.getToken());
        result.setReasonText(source.getReasonText());
        result.setAuthCode(source.getAuthCode());
        result.setProviderResponseCode(source.getResponseCode() + "-" + source.getProviderResponseCode());
        target.setResult(result);

        target.setStatus(determineStatus(source));

        List<PaymentAllocationResource> paymentAllocationResourceList = new ArrayList<>();
        paymentAllocationResourceList.add((PaymentAllocationResource.builder()
                .spectrumCoreDivisionId(source.getAllocSpcDvsnId())
                .billingAccountNumber(source.getAllocAccountNum())
                .subAccountNumber(source.getStatementCode())
                .amount(source.getAmount())
                .originalAmount(source.getAmount()).build()));
        target.setPaymentAllocations(paymentAllocationResourceList);
    }

    @AfterMapping
    default void afterCreditCardDepositMapping(@MappingTarget CreditCardDepositResource target, ArchivedTransaction source) {
        // Setting the payment method details
        CreditCardAuthorizationResource authorisation = new CreditCardAuthorizationResource();

        authorisation.setBillingName(mapNameToResource(source.getHolderName()));
        authorisation.setChannel(source.getChannel());

        authorisation.setPaymentMethod(CreditCardPaymentMethodResource.builder()
                .paymentMethodId(String.valueOf(source.getSpmId()))
                .cardholderName(source.getHolderName())
                .cardType(CreditCardTypeResource.fromValue(source.getPymtMethodType()))
                .expDate(ObjectUtils.isEmpty(source.getExpiryYear()) || ObjectUtils.isEmpty(source.getExpiryMonth())
                        ? null : YearMonth.of(Integer.parseInt(source.getExpiryYear()), Integer.parseInt(source.getExpiryMonth()))).build());

        CreditCardAuthorizationResultResource authorisationResult = new CreditCardAuthorizationResultResource();
        authorisationResult.setTransactionId(source.getProviderRefTxnId());
        authorisationResult.setToken(source.getToken());
        //TODO: NEED Clarity on which response code needs to be set
        authorisationResult.setResponseCode(TransactionResponseCodeResource.fromValue(source.getResponseCode()));
        authorisationResult.setCvvResponseCode(CVVResponseCodeResource.fromValue(source.getCvvResp()));
        authorisationResult.setAvsResponseCode(AVSResponseCodeResource.fromValue(source.getAvsResp()));
        authorisationResult.setAuthCode(source.getAuthCode());

        authorisation.setResult(authorisationResult);
        authorisation.setMaskedAccountNumber(target.getMaskedAccountNumber());

        authorisation.setTransactionId(source.getProviderRefTxnId());
        target.setCreditCardAuthTransaction(authorisation);

        //Setting the customer identity details
        setCustomerIdentityDetails(target, source);

        List<PaymentAllocationResource> paymentAllocationResourceList = new ArrayList<>();
        paymentAllocationResourceList.add(PaymentAllocationResource.builder()
                .spectrumCoreDivisionId(source.getAllocSpcDvsnId())
                .billingAccountNumber(source.getAllocAccountNum())
                .subAccountNumber(source.getStatementCode())
                .amount(source.getAmount())
                .build());
        target.setPaymentAllocations(paymentAllocationResourceList);

        target.setPaymentOrigin(mapPaymentOrigin(source));

    }

    @AfterMapping
    default void afterEFTDepositMapping(@MappingTarget EFTDepositResource target, ArchivedTransaction source) {
        //Setting the payment method details
        EFTValidationResource validation = new EFTValidationResource();

        EFTPaymentMethodInstanceResource pmInstance = new EFTPaymentMethodInstanceResource();
        pmInstance.setPaymentMethodId(String.valueOf(source.getSpmId()));
        pmInstance.setAccountNumber(source.getAccountNumber());
        pmInstance.setRoutingNumber(source.getRoutingNumber());
        pmInstance.setAccountHolderName(source.getHolderName());

        validation.setPaymentMethod(pmInstance);

        target.setEftValidationTxn(validation);

        //Set masked account number
        String accountNumber = source.getAccountNumber();
        target.setMaskedAccountNumber((!isEmpty(accountNumber) && accountNumber.length() >= 4) ? accountNumber.substring(accountNumber.length() - 4) : accountNumber);

        //Setting the customer identity details
        setCustomerIdentityDetails(target, source);

        List<PaymentAllocationResource> paymentAllocationResourceList = new ArrayList<>();
        paymentAllocationResourceList.add((PaymentAllocationResource.builder()
                .spectrumCoreDivisionId(source.getAllocSpcDvsnId())
                .billingAccountNumber(source.getAllocAccountNum())
                .subAccountNumber(source.getStatementCode())
                .amount(source.getAmount())
                .originalAmount(source.getAmount()).build()));
        target.setPaymentAllocations(paymentAllocationResourceList);

        target.setPaymentOrigin(mapPaymentOrigin(source));

    }

    @AfterMapping
    default void afterGenericConditionDepositMapping(@MappingTarget GenericConditionalDepositResource target, ArchivedTransaction source) {
        setCustomerIdentityDetails(target, source);

        List<PaymentAllocationResource> paymentAllocationResourceList = new ArrayList<>();
        paymentAllocationResourceList.add((PaymentAllocationResource.builder()
                .spectrumCoreDivisionId(source.getAllocSpcDvsnId())
                .billingAccountNumber(source.getAllocAccountNum())
                .subAccountNumber(source.getStatementCode())
                .amount(source.getAmount())
                .originalAmount(source.getAmount()).build()));
        target.setPaymentAllocations(paymentAllocationResourceList);

        target.setStatus(determineStatus(source));
    }

    default void setCustomerIdentityDetails(PaymentTransactionResource target, ArchivedTransaction source) {
        target.setCustomerIdentity(CustomerIdentityResource.builder()
                .billingAccountNumber(source.getAllocAccountNum())
                .spectrumCoreDivisionId(source.getAllocSpcDvsnId()).build());
    }

    default PaymentTransactionStatusResource determineStatus(ArchivedTransaction resource) {
        if (PaymentTransactionStatusResource.COMPLETE.toString().equals(resource.getStatus()) && ResponseCodeResource.SUCCESS.getValue().equals(resource.getResponseCode())) {
            return PaymentTransactionStatusResource.COMPLETE;
        } else if (!PaymentTransactionStatusResource.COMPLETE.toString().equals(resource.getStatus()) && ResponseCodeResource.SUCCESS.getValue().equals(resource.getResponseCode())) {
            return PaymentTransactionStatusResource.PENDING;
        } else if (resource.getResponseCode() != null) {
            return PaymentTransactionStatusResource.COMPLETE_ERROR;
        } else {
            return PaymentTransactionStatusResource.PENDING;
        }
    }

    default NameResource mapNameToResource(String name) {
        if (ObjectUtils.isEmpty(name)) {
            return null;
        }
        String[] split = name.split(" ", 2);
        NameResource nameResource = new NameResource().first(split[0]);
        if (split.length == 2) {
            nameResource = nameResource.last(split[1]);
        }
        return nameResource;
    }

    default Map<String, String> mapPaymentOrigin(ArchivedTransaction source) {

        Map<String, String> paymentOrigin = new HashMap<>();
        if (source.getDeviceId() != null) {
            paymentOrigin.put("deviceId", source.getDeviceId());
        }
        if (source.getIpAddress() != null) {
            paymentOrigin.put("ipAddress", source.getIpAddress());
        }
        if (source.getDeviceFingerprint() != null) {
            paymentOrigin.put("deviceFingerPrint", source.getDeviceFingerprint());
        }
        if (source.getPreferredUsername() != null) {
            paymentOrigin.put("preferredUsername", source.getPreferredUsername());
        }
        if (source.getIdentityGuid() != null) {
            paymentOrigin.put("identityGuid", source.getIdentityGuid());
        }

        return paymentOrigin;
    }

    default List<PaymentTransactionResource> minifyPaymentTransactionResource(List<PaymentTransactionResource> resources) {
        Map<String, List<PaymentAllocationResource>> paymentAllocationConsolidation = new HashMap<>();
        Map<String, BigDecimal> amountTotals = new HashMap<>();
        List<PaymentTransactionResource> minifiedResults = new ArrayList<>();

        resources.forEach(resource -> {
            List<PaymentAllocationResource> allocations = null;

            if (resource instanceof CashDepositResource) {
                allocations = ((CashDepositResource) resource).getPaymentAllocations();
            } else if (resource instanceof EFTDepositResource) {
                allocations = ((EFTDepositResource) resource).getPaymentAllocations();
            } else if (resource instanceof CreditCardTokenizeResource) {
                allocations = ((CreditCardTokenizeResource) resource).getPaymentAllocations();
            } else if (resource instanceof EFTRefundResource) {
                allocations = ((EFTRefundResource) resource).getPaymentAllocations();
            } else if (resource instanceof GenericConditionalDepositResource) {
                allocations = ((GenericConditionalDepositResource) resource).getPaymentAllocations();
            } else if (resource instanceof CashRefundResource) {
                allocations = ((CashRefundResource) resource).getPaymentAllocations();
            } else if (resource instanceof CreditCardRefundResource) {
                allocations = ((CreditCardRefundResource) resource).getPaymentAllocations();
            } else if (resource instanceof EFTConditionalDepositResource) {
                allocations = ((EFTConditionalDepositResource) resource).getPaymentAllocations();
            } else if (resource instanceof ExternallyCapturedDepositResource) {
                allocations = ((ExternallyCapturedDepositResource) resource).getPaymentAllocations();
            } else if (resource instanceof CreditCardDepositResource) {
                allocations = ((CreditCardDepositResource) resource).getPaymentAllocations();
            } else if (resource instanceof CreditCardConditionalDepositResource) {
                allocations = ((CreditCardConditionalDepositResource) resource).getPaymentAllocations();
            } else {
                if (minifiedResults.stream().noneMatch(finalResource -> Objects.equals(finalResource.getTransactionId(), resource.getTransactionId()))) {
                    minifiedResults.add(resource);
                }
            }

            if (allocations != null) {
                PaymentAllocationResource allocation = allocations.get(0);
                List<PaymentAllocationResource> existingAllocations;
                String resourceTransactionId = resource.getTransactionId();

                if (paymentAllocationConsolidation.containsKey(resourceTransactionId)) {
                    existingAllocations = paymentAllocationConsolidation.get(resourceTransactionId);
                    amountTotals.put(resourceTransactionId, amountTotals.get(resourceTransactionId).add(allocation.getAmount()));

                    Optional<PaymentAllocationResource> existingAllocation = existingAllocations.stream().filter(alloc -> Objects.equals(alloc.getBillingAccountNumber(), allocation.getBillingAccountNumber()) && Objects.equals(alloc.getSpectrumCoreDivisionId(), allocation.getSpectrumCoreDivisionId())).findFirst();
                    if (existingAllocation.isPresent()) {
                        existingAllocation.get().setAmount(existingAllocation.get().getAmount().add(allocation.getAmount()));
                    } else {
                        existingAllocations.add(allocation);
                    }
                } else {
                    existingAllocations = new ArrayList<>();
                    paymentAllocationConsolidation.put(resourceTransactionId, existingAllocations);
                    amountTotals.put(resourceTransactionId, allocation.getAmount());
                    minifiedResults.add(resource);
                    existingAllocations.add(allocation);
                }

            }
        });

        minifiedResults.forEach(resource -> {
            String resourceTransactionId = resource.getTransactionId();

            if (resource instanceof CashDepositResource) {
                ((CashDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CashDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof EFTDepositResource) {
                ((EFTDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((EFTDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof CreditCardTokenizeResource) {
                ((CreditCardTokenizeResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CreditCardTokenizeResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof EFTRefundResource) {
                ((EFTRefundResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((EFTRefundResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof GenericConditionalDepositResource) {
                ((GenericConditionalDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((GenericConditionalDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof CashRefundResource) {
                ((CashRefundResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CashRefundResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof CreditCardRefundResource) {
                ((CreditCardRefundResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CreditCardRefundResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof EFTConditionalDepositResource) {
                ((EFTConditionalDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((EFTConditionalDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof ExternallyCapturedDepositResource) {
                ((ExternallyCapturedDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((ExternallyCapturedDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof CreditCardDepositResource) {
                ((CreditCardDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CreditCardDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if (resource instanceof CreditCardConditionalDepositResource) {
                ((CreditCardConditionalDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CreditCardConditionalDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }
        });

        return minifiedResults;
    }

    default boolean parseBoolean(String value) {
        if (value == null) {
            return false;
        }
        switch (value.toLowerCase().trim()) {
            case "true":
            case "yes":
            case "1":
            case "y":
                return Boolean.TRUE;
            case "false":
            case "no":
            case "0":
            case "n":
                return Boolean.FALSE;
            default:
                return false;
        }
    }

}


