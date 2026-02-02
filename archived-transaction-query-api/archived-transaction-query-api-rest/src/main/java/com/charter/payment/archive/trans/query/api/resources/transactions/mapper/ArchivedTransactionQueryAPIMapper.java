package com.charter.payment.archive.trans.query.api.resources.transactions.mapper;

import com.charter.payment.archive.persist.domain.ArchivedFDPOTPTransaction;
import com.charter.payment.archive.persist.domain.ArchivedRecurringTransaction;
import com.charter.payment.archive.trans.query.api.resources.transactions.*;
import com.charter.payment.archive.trans.query.api.resources.ResponseCodeResource;
import com.charter.payment.archive.trans.query.api.resources.biller_notifications.BillerPostingStatusResource;
import com.charter.payment.domain.trans.PaymentTransactionStatus;
import org.mapstruct.*;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface ArchivedTransactionQueryAPIMapper {
    // Map: ArchivedTransaction -> PaymentTransactionResource (controller needs to return PaymentTransactionResource)
    //Identify and populate the fields

    List<PaymentTransactionStatus> mapPaymentTransactionStatusResourceToDomain(List<PaymentTransactionStatusResource> resource);

    @Mapping(target = "paymentMethod", ignore = true)
    @Mapping(target = "maskedAccountNumber", source = "lastFour")
    @Mapping(target = "channel", source = "source")
    CreditCardConditionalDepositResource mapArchivedRecurringTransactionToCreditCardConditionalDepositResource(ArchivedRecurringTransaction source);

    @Mapping(target = "paymentMethod", ignore = true)
    @Mapping(target = "maskedAccountNumber", source = "lastFour")
    @Mapping(target = "channel", source = "source")
    EFTConditionalDepositResource mapArchivedRecurringTransactionToEFTConditionalDepositResource(ArchivedRecurringTransaction archivedRecurringTransaction);

    @Mapping(target = "providerRefTransId", source = "source.providerRefTransactionId")
    @Mapping(target = "maskedAccountNumber", source = "lastFour")
    @Mapping(target = "transactionId", source = "fdpotpCompositeID.transactionId")
    CreditCardDepositResource mapArchived_FDP_OTP_TransactionToCreditCardResource(ArchivedFDPOTPTransaction source);

    @Mapping(target = "providerRefTransId", source = "source.providerRefTransactionId")
    @Mapping(target = "maskedAccountNumber", source = "lastFour")
    @Mapping(target = "transactionId", source = "fdpotpCompositeID.transactionId")
    EFTDepositResource mapArchived_FDP_OTP_TransactionToEFTDepositResource(ArchivedFDPOTPTransaction source);

    @Mapping(target = "paymentMethod", ignore = true)
    @Mapping(target = "channel", source = "source")
    GenericConditionalDepositResource mapArchivedRecurringTransactionToGenericConditionalDepositResource(ArchivedRecurringTransaction source);

    default NameResource mapNameToResource(String name) {
        if(ObjectUtils.isEmpty(name)){
            return null;
        }
        String[] split = name.split(" ", 2);
        NameResource nameResource = new NameResource().first(split[0]);
        if (split.length == 2) {
            nameResource = nameResource.last(split[1]);
        }
        return nameResource;
    }

    default PaymentTransactionStatusResource determineStatus(ArchivedRecurringTransaction resource) {
        if (BillerPostingStatusResource.NOTIFIED.getValue().equals(resource.getPostingStatus()) && ResponseCodeResource.SUCCESS.getValue().equals(resource.getResponseCode())) {
            return PaymentTransactionStatusResource.COMPLETE;
        } else if (!BillerPostingStatusResource.NOTIFIED.getValue().equals(resource.getPostingStatus()) && ResponseCodeResource.SUCCESS.getValue().equals(resource.getResponseCode())) {
            return PaymentTransactionStatusResource.PENDING;
        } else if (resource.getResponseCode() != null) {
            return PaymentTransactionStatusResource.COMPLETE_ERROR;
        } else {
            return PaymentTransactionStatusResource.PENDING;
        }
    }

    @AfterMapping
    default void afterEFTConditionalDepositMapping(@MappingTarget EFTConditionalDepositResource target, ArchivedRecurringTransaction source) {
        //  Setting payment Method details
        EFTPaymentMethodInstanceResource pm = new EFTPaymentMethodInstanceResource();
        pm.setPaymentMethodId(String.valueOf(source.getSpmId()));
        pm.setAccountHolderName(source.getHolderName());
        pm.setRoutingNumber(source.getRoutingNumber());
        pm.setAccountNumber(source.getAccountNumber());
        target.setPaymentMethod(pm);

        EFTConditionalDepositResultResource result = new EFTConditionalDepositResultResource();
        result.setTransactionId(source.getTransactionId());
        result.setReasonText(source.getReasonText());
        result.setProviderResponseCode(source.getResponseCode() + "-" + source.getProviderResponseCode());
        target.setResult(result);

        //Setting the customer identity details
        setCustomerIdentityDetails(target, source);

        target.setStatus(determineStatus(source));

        List<PaymentAllocationResource> paymentAllocationResourceList = new ArrayList<>();
        paymentAllocationResourceList.add((PaymentAllocationResource.builder()
                .spectrumCoreDivisionId(source.getDivisionId())
                .billingAccountNumber(source.getBillingAccountNumber())
                .subAccountNumber(source.getStatementCode())
                .soloAccountNumber(source.getSoloAccountNumber())
                .amount(source.getAmount())
                .originalAmount(source.getAmount()).build()));
        target.setPaymentAllocations(paymentAllocationResourceList);
    }

    @AfterMapping
    default void afterCreditCardConditionalDepositMapping(@MappingTarget CreditCardConditionalDepositResource target, ArchivedRecurringTransaction source) {
        //Setting the payment method details
        target.setPaymentMethod(CreditCardPaymentMethodResource.builder()
            .paymentMethodId(String.valueOf(source.getSpmId()))
            .cardholderName(source.getHolderName())
            .cardType(CreditCardTypeResource.fromValue(source.getPaymentMethodType()))
            .expDate(
                    ObjectUtils.isEmpty(source.getExpiryYear()) || ObjectUtils.isEmpty(source.getExpiryMonth())
                            ? null
                            : YearMonth.of(Integer.parseInt(source.getExpiryYear()), Integer.parseInt(source.getExpiryMonth()))
            ).build()
        );
        //Setting the customer identity details
        setCustomerIdentityDetails(target, source);

        CreditCardConditionalDepositResultResource result = new CreditCardConditionalDepositResultResource();
        result.setTransactionId(source.getTransactionId());
        result.setToken(source.getToken());
        result.setReasonText(source.getReasonText());
        result.setProviderResponseCode(source.getResponseCode() + "-" + source.getProviderResponseCode());
        target.setResult(result);

        target.setStatus(determineStatus(source));

        List<PaymentAllocationResource> paymentAllocationResourceList= new ArrayList<>();
        paymentAllocationResourceList.add((PaymentAllocationResource.builder()
            .spectrumCoreDivisionId(source.getDivisionId())
            .billingAccountNumber(source.getBillingAccountNumber())
            .subAccountNumber(source.getStatementCode())
            .soloAccountNumber(source.getSoloAccountNumber())
            .amount(source.getAmount())
            .originalAmount(source.getAmount()).build()));
        target.setPaymentAllocations(paymentAllocationResourceList);
    }

    @AfterMapping
    default void afterCreditCardDepositMapping(@MappingTarget CreditCardDepositResource target, ArchivedFDPOTPTransaction source){
        // Setting the payment method details
        CreditCardAuthorizationResource authorisation = new CreditCardAuthorizationResource();

        authorisation.setBillingName(mapNameToResource(source.getHolderName()));
        authorisation.setChannel(source.getChannel());

        authorisation.setPaymentMethod(CreditCardPaymentMethodResource.builder()
                .paymentMethodId(String.valueOf(source.getSpmId()))
                .cardholderName(source.getHolderName())
                .cardType(CreditCardTypeResource.fromValue(source.getPaymentMethodType()))
                .expDate(ObjectUtils.isEmpty(source.getExpiryYear()) || ObjectUtils.isEmpty(source.getExpiryMonth())
                        ? null : YearMonth.of(Integer.parseInt(source.getExpiryYear()),Integer.parseInt(source.getExpiryMonth()))).build());

        CreditCardAuthorizationResultResource authorisationResult = new CreditCardAuthorizationResultResource();
        authorisationResult.setTransactionId(source.getProviderRefTransactionId());
        authorisationResult.setToken(source.getToken());
        authorisationResult.setCvvResponseCode(CVVResponseCodeResource.fromValue(source.getCvvResponseCode()));
        authorisationResult.setAvsResponseCode(AVSResponseCodeResource.fromValue(source.getAvsResponseCode()));

        authorisation.setResult(authorisationResult);
        authorisation.setMaskedAccountNumber(target.getMaskedAccountNumber());

        authorisation.setTransactionId(source.getProviderRefTransactionId());
        target.setCreditCardAuthTransaction(authorisation);

        //Setting the customer identity details
        setCustomerIdentityDetails(target, source);

        List<PaymentAllocationResource> paymentAllocationResourceList = new ArrayList<>();
        paymentAllocationResourceList.add(PaymentAllocationResource.builder()
                .spectrumCoreDivisionId(source.getDivisionId())
                .billingAccountNumber(source.getBillingAccountNumber())
                .subAccountNumber(source.getStatementCode())
                .soloAccountNumber(source.getSoloAccountNumber())
                .amount(source.getAmount())
                .build());
        target.setPaymentAllocations(paymentAllocationResourceList);

        target.setPaymentOrigin(mapPaymentOrigin(source));

    }

    @AfterMapping
    default void afterEFTDepositMapping(@MappingTarget EFTDepositResource target, ArchivedFDPOTPTransaction source) {
        //Setting the payment method details
        EFTValidationResource validation = new EFTValidationResource();

        EFTPaymentMethodInstanceResource pmInstance = new EFTPaymentMethodInstanceResource();
        pmInstance.setPaymentMethodId(String.valueOf(source.getSpmId()));
        pmInstance.setAccountNumber(source.getAccountNumber());
        pmInstance.setRoutingNumber(source.getRoutingNumber());
        pmInstance.setAccountHolderName(source.getHolderName());

        validation.setPaymentMethod(pmInstance);

        target.setEftValidationTxn(validation);

        //Setting the customer identity details
        setCustomerIdentityDetails(target, source);

        List<PaymentAllocationResource> paymentAllocationResourceList = new ArrayList<>();
        paymentAllocationResourceList.add((PaymentAllocationResource.builder()
                .spectrumCoreDivisionId(source.getDivisionId())
                .billingAccountNumber(source.getBillingAccountNumber())
                .subAccountNumber(source.getStatementCode())
                .soloAccountNumber(source.getSoloAccountNumber())
                .amount(source.getAmount())
                .originalAmount(source.getAmount()).build()));
        target.setPaymentAllocations(paymentAllocationResourceList);

        target.setPaymentOrigin(mapPaymentOrigin(source));

    }

    @AfterMapping
    default void afterGenericConditionDepositMapping(@MappingTarget GenericConditionalDepositResource target, ArchivedRecurringTransaction source) {
        setCustomerIdentityDetails(target, source);

        List<PaymentAllocationResource> paymentAllocationResourceList = new ArrayList<>();
        paymentAllocationResourceList.add((PaymentAllocationResource.builder()
                .spectrumCoreDivisionId(source.getDivisionId())
                .billingAccountNumber(source.getBillingAccountNumber())
                .subAccountNumber(source.getStatementCode())
                .soloAccountNumber(source.getSoloAccountNumber())
                .amount(source.getAmount())
                .originalAmount(source.getAmount()).build()));
        target.setPaymentAllocations(paymentAllocationResourceList);

        target.setStatus(determineStatus(source));
    }

    default void setCustomerIdentityDetails(PaymentTransactionResource target, ArchivedRecurringTransaction source) {
        target.setCustomerIdentity(CustomerIdentityResource.builder()
                .billingAccountNumber(source.getBillingAccountNumber())
                .soloAccountNumber(source.getSoloAccountNumber())
                .spectrumCoreDivisionId(source.getDivisionId()).build());
    }

    default void setCustomerIdentityDetails(PaymentTransactionResource target, ArchivedFDPOTPTransaction source) {
        target.setCustomerIdentity(CustomerIdentityResource.builder()
                .billingAccountNumber(source.getBillingAccountNumber())
                .soloAccountNumber(source.getSoloAccountNumber())
                .spectrumCoreDivisionId(source.getDivisionId()).build());
    }

    default PaymentTransactionResource mapArchivedTransactionToPaymentTransactionResource(ArchivedFDPOTPTransaction source) {
        if (source == null) {
            return null;
        }
        if (MappingConstants.PAYMENT_METHOD_CARD.equalsIgnoreCase(source.getPaymentMethod())) {
            return mapArchived_FDP_OTP_TransactionToCreditCardResource(source);
        } else if (MappingConstants.PAYMENT_METHOD_EFT.equalsIgnoreCase(source.getPaymentMethod())) {
            return mapArchived_FDP_OTP_TransactionToEFTDepositResource(source);
        }else {
            throw new UnsupportedOperationException("Transaction of type " + source.getClass() + " is not supported!");
        }
    }

    default PaymentTransactionResource mapArchivedTransactionToPaymentTransactionResource(ArchivedRecurringTransaction source){
        if(source == null){
            return null;
        }

        if (MappingConstants.PAYMENT_METHOD_CARD.equalsIgnoreCase(source.getPaymentMethod())) {
            return mapArchivedRecurringTransactionToCreditCardConditionalDepositResource(source);
        } else if (MappingConstants.PAYMENT_METHOD_EFT.equalsIgnoreCase(source.getPaymentMethod())) {
            return mapArchivedRecurringTransactionToEFTConditionalDepositResource(source);
        } else if (source instanceof ArchivedRecurringTransaction) {
            return mapArchivedRecurringTransactionToGenericConditionalDepositResource(source);
        } else {
            throw new UnsupportedOperationException("Transaction of type " + source.getClass() + " is not supported!");
        }
    }

    default List<PaymentTransactionResource> mapArchivedFDPOTPTransactionListToPaymentTransactionResourceList(List<ArchivedFDPOTPTransaction> sourceList){

        List<PaymentTransactionResource> resourceList = new ArrayList<>();

        for (ArchivedFDPOTPTransaction source : sourceList)
        {
            if(source!=null) {
                resourceList.add(mapArchivedTransactionToPaymentTransactionResource(source));
            }

        }

        return resourceList;
    }

    default List<PaymentTransactionResource> mapArchivedRecurringTransactionListToPaymentTransactionResourceList(List<ArchivedRecurringTransaction> sourceList){

        List<PaymentTransactionResource> resourceList = new ArrayList<>();

        for (ArchivedRecurringTransaction source : sourceList)
        {
            if(source!=null) {
                resourceList.add(mapArchivedTransactionToPaymentTransactionResource(source));
            }
        }

        return resourceList;
    }

    /**
     * This function combines all allocations from a result set into one, aggregating their amounts, and putting all the allocations on one transaction record
     */
    default List<PaymentTransactionResource> minifyPaymentTransactionResource( List<PaymentTransactionResource> resources ){
        Map<String, List<PaymentAllocationResource>> paymentAllocationConsolidation = new HashMap<>();
        Map<String, BigDecimal> amountTotals = new HashMap<>();
        List<PaymentTransactionResource> minifiedResults = new ArrayList<>();

        resources.forEach( resource -> {
            List<PaymentAllocationResource> allocations = null;

            if( resource instanceof CashDepositResource ){
                allocations = ((CashDepositResource) resource).getPaymentAllocations();
            }else if( resource instanceof EFTDepositResource ){
                allocations = ((EFTDepositResource) resource).getPaymentAllocations();
            }else if( resource instanceof CreditCardTokenizeResource ){
                allocations = ((CreditCardTokenizeResource) resource).getPaymentAllocations();
            }else if( resource instanceof EFTRefundResource ) {
                allocations = ((EFTRefundResource) resource).getPaymentAllocations();
            }else if( resource instanceof GenericConditionalDepositResource ) {
                allocations = ((GenericConditionalDepositResource) resource).getPaymentAllocations();
            }else if( resource instanceof CashRefundResource ) {
                allocations = ((CashRefundResource) resource).getPaymentAllocations();
            }else if( resource instanceof CreditCardRefundResource ) {
                allocations = ((CreditCardRefundResource) resource).getPaymentAllocations();
            }else if( resource instanceof EFTConditionalDepositResource ) {
                allocations = ((EFTConditionalDepositResource) resource).getPaymentAllocations();
            }else if( resource instanceof ExternallyCapturedDepositResource ) {
                allocations = ((ExternallyCapturedDepositResource) resource).getPaymentAllocations();
            } else if( resource instanceof CreditCardDepositResource ) {
                allocations = ((CreditCardDepositResource) resource).getPaymentAllocations();
            }else if( resource instanceof CreditCardConditionalDepositResource ){
                allocations = ((CreditCardConditionalDepositResource) resource).getPaymentAllocations();
            }else{
                if(minifiedResults.stream().noneMatch(finalResource -> Objects.equals(finalResource.getTransactionId(), resource.getTransactionId()))){
                    minifiedResults.add(resource);
                }
            }

            if( allocations != null ){
                PaymentAllocationResource allocation = allocations.get(0);
                List<PaymentAllocationResource> existingAllocations;
                String resourceTransactionId = resource.getTransactionId();

                if (paymentAllocationConsolidation.containsKey(resourceTransactionId)) {
                    existingAllocations = paymentAllocationConsolidation.get(resourceTransactionId);
                    amountTotals.put( resourceTransactionId, amountTotals.get(resourceTransactionId).add(allocation.getAmount()));

                    Optional<PaymentAllocationResource> existingAllocation = existingAllocations.stream().filter(alloc -> Objects.equals(alloc.getBillingAccountNumber(), allocation.getBillingAccountNumber()) && Objects.equals(alloc.getSpectrumCoreDivisionId(), allocation.getSpectrumCoreDivisionId())).findFirst();
                    if( existingAllocation.isPresent() ) {
                        existingAllocation.get().setAmount( existingAllocation.get().getAmount().add( allocation.getAmount() ));
                    }else{
                        existingAllocations.add(allocation);
                    }
                } else {
                    existingAllocations = new ArrayList<>();
                    paymentAllocationConsolidation.put(resourceTransactionId, existingAllocations);
                    amountTotals.put( resourceTransactionId, allocation.getAmount());
                    minifiedResults.add(resource);
                    existingAllocations.add(allocation);
                }

            }
        });

        minifiedResults.forEach( resource -> {
            String resourceTransactionId = resource.getTransactionId();

            if( resource instanceof CashDepositResource ){
                ((CashDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CashDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }else if( resource instanceof EFTDepositResource ){
                ((EFTDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((EFTDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }else if( resource instanceof CreditCardTokenizeResource ){
                ((CreditCardTokenizeResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CreditCardTokenizeResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }else if( resource instanceof EFTRefundResource ) {
                ((EFTRefundResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((EFTRefundResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }else if( resource instanceof GenericConditionalDepositResource ) {
                ((GenericConditionalDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((GenericConditionalDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }else if( resource instanceof CashRefundResource ) {
                ((CashRefundResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CashRefundResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }else if( resource instanceof CreditCardRefundResource ) {
                ((CreditCardRefundResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CreditCardRefundResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }else if( resource instanceof EFTConditionalDepositResource ) {
                ((EFTConditionalDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((EFTConditionalDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }else if( resource instanceof ExternallyCapturedDepositResource ) {
                ((ExternallyCapturedDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((ExternallyCapturedDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            } else if( resource instanceof CreditCardDepositResource ) {
                ((CreditCardDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CreditCardDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }else if( resource instanceof CreditCardConditionalDepositResource ){
                ((CreditCardConditionalDepositResource) resource).setPaymentAllocations(paymentAllocationConsolidation.get(resourceTransactionId).stream()
                        .filter(allocation -> allocation.getAmount().compareTo(BigDecimal.ZERO) > 0)
                        .toList());
                ((CreditCardConditionalDepositResource) resource).setAmount(amountTotals.get(resourceTransactionId));
            }
        });

        return minifiedResults;
    }

    default Map<String, String> mapPaymentOrigin(ArchivedFDPOTPTransaction source){

        Map<String, String> paymentOrigin = new HashMap<>();
        if (source.getOriginDeviceid() != null){
            paymentOrigin.put("deviceId", source.getOriginDeviceid());
        }
        if (source.getIpaddress() != null){
            paymentOrigin.put("ipAddress", source.getIpaddress());
        }
        if (source.getDevicefingerprint() != null){
            paymentOrigin.put("deviceFingerPrint", source.getDevicefingerprint());
        }
        if (source.getPreferredusername() != null){
            paymentOrigin.put("preferredUsername", source.getPreferredusername());
        }
        if (source.getIdentityguid() != null){
            paymentOrigin.put("identityGuid", source.getIdentityguid());
        }

        return paymentOrigin;
    }

}