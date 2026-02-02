package com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper;


import com.charter.payment.archive.persist.domain.*;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedPayment;
import com.charter.payment.archive.persist.domain.views.ArchivedMisappliedTask;
import com.charter.payment.archive.persist.resource.MisappliedPaymentTasksResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.*;
import org.mapstruct.*;

import java.util.*;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR,collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface ArchivedPaymentExceptionsMapper {

    @Mapping(target = "originalDepositTransactionId", source = "transactionId")
    ReturnRecordResource mapArchivedReturnPaymentExceptionToReturnRecordResource(ArchivedReturnPaymentException archivedReturn);

    @AfterMapping
    default void afterMappingReturn(@MappingTarget ReturnRecordResource target, ArchivedReturnPaymentException source){
        PaymentAllocationResource pymtAlloc = PaymentAllocationResource.builder().build();
        pymtAlloc.setAmount(source.getReturnAmountDue());
        pymtAlloc.setBillingAccountNumber(source.getAccountNumber());
        pymtAlloc.setSpectrumCoreDivisionId(source.getSpcDivisionId());
        pymtAlloc.setAdjustmentType(AdjustmentTypeResource.RETURN);

        target.setPaymentAllocations(Set.of(pymtAlloc));
    }

    List<ReturnRecordResource> mapArchivedReturnPaymentExceptionListToReturnRecordResourceList(List<ArchivedReturnPaymentException> archviedReturns);

    @Mapping(target = "createdAt", source = "receiptTimestamp")
    @Mapping(target = "createdBy.emailAddress", source = "agentId")
    RefundRequestResource mapArchivedRefundPaymentExceptionToRefundRequestResource(ArchivedRefundPaymentException archivedRefund);
    List<RefundRequestResource> mapArchivedRefundPaymentExceptionListToRefundRequestResourceList(List<ArchivedRefundPaymentException> archivedRefunds);

    @AfterMapping
    default void afterMappingRefund(@MappingTarget RefundRequestResource refund, ArchivedRefundPaymentException archivedRefund) {
        RefundAttemptResource refundAttemptResource = new RefundAttemptResource();
        refundAttemptResource.setRefundTransactionId(archivedRefund.getTransactionId());
        refund.setRefundAttempts(Collections.singletonList(refundAttemptResource));

        PaymentAllocationResource pymtAlloc = PaymentAllocationResource.builder().build();
        pymtAlloc.setAmount(archivedRefund.getAmount());
        pymtAlloc.setBillingAccountNumber(archivedRefund.getAccountNumber());
        pymtAlloc.setSpectrumCoreDivisionId(archivedRefund.getSpcDivisionId());
        pymtAlloc.setOriginalAmount(archivedRefund.getOriginalAmount());
        pymtAlloc.setAdjustmentType(AdjustmentTypeResource.REFUND);

        refund.setPaymentAllocations(Set.of(pymtAlloc));
    }

    @Mapping(target = "depositTransactionId", source = "transactionId")
    ChargebackRecordResource mapArchivedChargebackPaymentExceptionToChargebackRecordResource(ArchivedChargebackPaymentException archivedChargebackPaymentException);

    @AfterMapping
    default void afterMappingArchivedChargebackPaymentExceptionToChargebackRecordResource(@MappingTarget ChargebackRecordResource target,
                                                                                          ArchivedChargebackPaymentException source){
        PaymentAllocationResource allocation = PaymentAllocationResource.builder().adjustmentType(AdjustmentTypeResource.CHARGEBACK)
                .spectrumCoreDivisionId(source.getSpcDivisionId()).billingAccountNumber(source.getAccountNumber())
                .amount(source.getChargebackAmount()).originalAmount(source.getAmount()).build();

        target.setPaymentAllocations(Set.of(allocation));
    }

    List<ChargebackRecordResource> mapArchivedChargebackPaymentExceptionListToChargebackRecordResourceList(List<ArchivedChargebackPaymentException> archivedChargebackPaymentExceptions);

    @AfterMapping
    default void afterMappingArchivedChargebackPaymentException(@MappingTarget List<ChargebackRecordResource> target, List<ArchivedChargebackPaymentException> source) {
        Map<Long, ChargebackRecordResource> mappedChargebackEventsCombined = new HashMap<>();
        for (int i = 0; i < source.size(); i++) {
            ArchivedChargebackPaymentException archivedChargeback = source.get(i);
            ChargebackRecordResource mappedChargeback = target.get(i);

            ChargebackEventResource event = new ChargebackEventResource();
            event.setEventType(ChargebackEventTypeResource.fromValue(archivedChargeback.getEventType()));
            event.setTimestamp(archivedChargeback.getPeCreatedDate());
            // Sorting the chargeback to have all the events associated with a chargeback to be under same chargeback object.
            if (mappedChargebackEventsCombined.get(source.get(i).getId()) != null) {
                List<ChargebackEventResource> combinedChargebackEvent = mappedChargebackEventsCombined.get(source.get(i).getId()).getChargebackEvents();
                combinedChargebackEvent.add(event);
                combinedChargebackEvent.sort((e1, e2) -> e1.getTimestamp().compareTo(e2.getTimestamp()));
            } else {
                mappedChargeback.setChargebackEvents(new ArrayList<>(List.of(event)));
                mappedChargebackEventsCombined.put(source.get(i).getId(), mappedChargeback);
            }
        }
        //Sort chargebacks on chargebackDate in reverse order to match the data in recent tab
        List<ChargebackRecordResource> sortedChargebacks = new ArrayList<>(mappedChargebackEventsCombined.values());
        sortedChargebacks.sort(Comparator.comparing(
                ChargebackRecordResource::getChargebackDate,
                Comparator.nullsFirst(Comparator.naturalOrder())
        ).reversed());
        target.clear();
        target.addAll(sortedChargebacks);

    }


   //@Mapping(target = "createdBy" , ignore = true)
   List<MisappliedPaymentRequestResource> mapArchivedMisappliedPaymentExceptionsToMisappliedPaymentRequestResources(List<ArchivedMisappliedPaymentException> archivedMisappliedPaymentExceptions);


    @Mappings({
            @Mapping(target = "createdBy" , ignore = true),
            @Mapping(target = "approvedBy" , ignore = true),
            @Mapping(target="tmsTicketNumber", source="ticketNumber"),
            @Mapping(target = "reason", ignore = true),
            @Mapping(target = "originalDepositTransactionId", source="transactionId")})
    MisappliedPaymentRequestResource mapArchivedMisappliedPaymentExceptionToMisappliedPaymentRequestResource(ArchivedMisappliedPaymentException archivedMisappliedPaymentException)  ;

    @AfterMapping
   default void afterMappingArchivedMisappliedPaymentException(@MappingTarget List<MisappliedPaymentRequestResource> target, List<ArchivedMisappliedPaymentException> source){
       for(int i=0; i<source.size(); i++) {
           ArchivedMisappliedPaymentException archivedMisappliedPayment = source.get(i);
           MisappliedPaymentRequestResource mappedMisappliedPayment = target.get(i);

           NameResource createdBy = new NameResource(null,null,null,archivedMisappliedPayment.getCreatedBy());
           UserResource createdByUser = new UserResource();
           createdByUser.setName(createdBy);

           NameResource approvedBy = new NameResource(null,null,null,archivedMisappliedPayment.getApprover());
           UserResource approvedByUser = new UserResource();
           approvedByUser.setName(approvedBy);

           mappedMisappliedPayment.setCreatedBy(createdByUser);
           mappedMisappliedPayment.setApprovedBy(approvedByUser);

           Set<PaymentAllocationResource> paResourceSet = new HashSet<>();

           PaymentAllocationResource paResource = PaymentAllocationResource.builder().billerInstance(String.valueOf(archivedMisappliedPayment.getBillerNotificationId()))
                   .billingAccountNumber(archivedMisappliedPayment.getAccountNumber()).spectrumCoreDivisionId(archivedMisappliedPayment.getSpcDivisionId())
                   .adjustmentType(AdjustmentTypeResource.MISAPPLIED_PAYMENT).amount(archivedMisappliedPayment.getAmount()).build();

           paResourceSet.add(paResource);

           mappedMisappliedPayment.setPaymentAllocations(paResourceSet);
       }
   }

   List<PaymentExceptionStatus> mapPaymentExceptionStatusResourceToPaymentExceptionStatus(List<PaymentExceptionsStatusResource> statusResources);

    List<MisappliedPaymentTasksResource> mapArchivedMisappliedPaymentsTaskListToMisappliedPaymentsTasksResourceList(List<ArchivedMisappliedTask> userTasks);

    @Mappings({
            @Mapping(target = "approvedBy", source="combinedName"),
            @Mapping(target = "dataSource", source="src"),
            @Mapping(target = "exceptionId", source="excnId"),
            @Mapping(target = "totalAmount", source="totalAmt")})
    MisappliedPaymentTasksResource mapArchivedMisappliedPaymentTaskToMisappliedPaymentTaskResource(ArchivedMisappliedTask userTask);
}
