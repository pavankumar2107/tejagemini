package com.charter.payment.archive.trans.query.api.resources.payment_exceptions.mapper;

import com.charter.payment.archive.persist.domain.views.*;
import com.charter.payment.archive.persist.resource.AllocationModel;
import com.charter.payment.archive.persist.resource.RefundTasksResource;
import com.charter.payment.archive.trans.query.api.resources.payment_exceptions.*;
import org.mapstruct.*;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.charter.payment.archive.persist.domain.views.ArchivedRefundTransaction;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.CONSTRUCTOR,collectionMappingStrategy = CollectionMappingStrategy.ADDER_PREFERRED)
public interface ArchivedPaymentExceptionsViewMapper {

    //Refunds
    @Mappings({
            @Mapping(target = "assignedTo.name.combinedName", source = "assignedToUserName"),
            @Mapping(target = "assignedTo.userId", source = "assignedToUserId"),
            @Mapping(target = "approvedBy.name.combinedName", source = "approvedByUserName"),
            @Mapping(target = "approvedBy.userId", source = "approvedByUserId")
    })
    RefundRequestResource mapArchivedRefundPaymentExceptionViewToRefundRequestResource(ArchivedRefundTransaction archivedRefund);

    @Mappings({
            @Mapping(source = "reqLogTimestamp", target = "timestamp")
    })
    List<RequestLogResource> mapArchivedRefundLogToRequestLogResourceList(List<ArchivedRefundLog> archivedRefundLogs);

    @AfterMapping
    default void afterMappingRefundLog(@MappingTarget RequestLogResource requestLog, ArchivedRefundLog archivedRefundLog) {
        requestLog.setType(!ObjectUtils.isEmpty(archivedRefundLog.getLogType())
                ? RequestLogTypeResource.valueOf(archivedRefundLog.getLogType()) : null);

        UserResource user = new UserResource();
        user.setUserId(archivedRefundLog.getRlApplicationUserid());
        user.setName(NameResource.builder().combinedName(archivedRefundLog.getRlApplicationUser()).build());
        requestLog.setUser(user);
    }

    @Mappings({
            @Mapping(source = "refAttStatus", target = "refundAttemptStatus"),
            @Mapping(source = "exceptionId", target = "refundRequestId"),
            @Mapping( target = "exceptionFailureReasonMessage", ignore = true)
    })
    RefundTasksResource mapArchivedRefundTaskToRefundTasksResource(ArchivedRefundTask refundTask);
    @AfterMapping
    default void afterMappingRefundTask(@MappingTarget RefundTasksResource refundTask, ArchivedRefundTask archivedRefundTask) {
        AllocationModel allocation = new AllocationModel();
        allocation.setScDivId(archivedRefundTask.getSpectrumCoreDivisionId());
        allocation.setBan(archivedRefundTask.getBillingAccountNumber());
        allocation.setBillerInstanceId(archivedRefundTask.getBillerInstance());

        refundTask.setAllocations(List.of(allocation));
    }



    List<RefundTasksResource> mapArchivedRefundTaskListToRefundTasksResourceList(List<ArchivedRefundTask> refundTasks);

    @AfterMapping
    default void afterMappingRefund(@MappingTarget RefundRequestResource refund, ArchivedRefundTransaction archivedRefund) {

        refund.setCreatedBy(mapUserToUserResource(archivedRefund.getCreatedByUser(), archivedRefund.getCreatedByUserId()));
        refund.setApprovedBy(mapUserToUserResource(archivedRefund.getApprovedByUserName(), archivedRefund.getApprovedByUserId()));
        refund.setAssignedTo(mapUserToUserResource(archivedRefund.getAssignedToUserName(), archivedRefund.getAssignedToUserId()));

        RefundAttemptResource refundAttemptResource = new RefundAttemptResource();
        refundAttemptResource.setRefundTransactionId(archivedRefund.getTransId());
        refundAttemptResource.setSubmittedTimestamp(archivedRefund.getProcessedTimestamp());
        refundAttemptResource.setRefundMethod(RefundMethodResource.fromValue(archivedRefund.getSource()));

        refundAttemptResource.setInitiatedBy(mapUserToUserResource(archivedRefund.getCreatedByUser(), archivedRefund.getCreatedByUserId()));
        refundAttemptResource.setRefundTransactionId(archivedRefund.getTransId());
        refundAttemptResource.setRefundRequestId(archivedRefund.getRefundRequestId());
        refundAttemptResource.setStatus(RefundAttemptStatusResource.fromValue(archivedRefund.getRefundAttemptStatus()));
        refundAttemptResource.setFailureReasonMessage(archivedRefund.getFailureReasonMessage());
        refundAttemptResource.setFailureSource(archivedRefund.getFailureSource() == null ? null : RefundFailureSourceResource.valueOf(archivedRefund.getFailureSource()));
        refundAttemptResource.setCompletedTimestamp(archivedRefund.getCompletedTimestamp());

        RefundFailureResource refundFailureResource = new RefundFailureResource();
        refundFailureResource.setFailureSource(archivedRefund.getFailureSource() == null ? null : RefundFailureSourceResource.valueOf(archivedRefund.getFailureSource()));
        refundFailureResource.setReasonMessage(archivedRefund.getFailureReasonMessage());
        //TODO: UPDATE uncomment reason code in persistence and below once SPS-5073 is done
        //refundFailureResource.setReasonCode(archivedRefund.getFailureReasonCode());
        refundFailureResource.setFailureDate(archivedRefund.getFailureSource() == null ? null : archivedRefund.getCompletedTimestamp().toLocalDate());
        refundAttemptResource.setRefundFailure(refundFailureResource);
        refund.setRefundAttempts(Collections.singletonList(refundAttemptResource));

        PaymentAllocationResource pymtAlloc = PaymentAllocationResource.builder().build();
        pymtAlloc.setAmount(archivedRefund.getAmount());
        pymtAlloc.setBillerInstance(archivedRefund.getBillerInstance());
        pymtAlloc.setBillingAccountNumber(archivedRefund.getAccountNum());
        pymtAlloc.setSpectrumCoreDivisionId(archivedRefund.getSpcDvsnId());
        pymtAlloc.setOriginalAmount(archivedRefund.getAmount());
        pymtAlloc.setAdjustmentType(AdjustmentTypeResource.REFUND);

        AllocationReversalResource allocationReversalResource = new AllocationReversalResource();
        allocationReversalResource.setReversalId(archivedRefund.getReversalId());
        allocationReversalResource.setAmount(archivedRefund.getAmount());
        allocationReversalResource.setStatus(archivedRefund.getReversalStatus() == null ? null : ReversalStatusResource.valueOf(archivedRefund.getReversalStatus()));
        allocationReversalResource.setSubmittedBy(mapUserToUserResource(archivedRefund.getReversalCreatedByUser(), archivedRefund.getReversalCreatedByUserId()));
        allocationReversalResource.setApprovedBy(mapUserToUserResource(archivedRefund.getReversalApprovedByUser(), archivedRefund.getReversalApprovedByUserId()));
        allocationReversalResource.setReason(archivedRefund.getReversalReason());
        allocationReversalResource.setNotes(archivedRefund.getReversalNotes());
        allocationReversalResource.setCreatedAt(archivedRefund.getReversalCreatedAt());

        pymtAlloc.setReversals(Arrays.asList(allocationReversalResource));
        refund.setPaymentAllocations(Set.of(pymtAlloc));
    }

    List<RefundRequestResource> mapArchivedRefundPaymentExceptionViewListToRefundRequestResourceList(List<ArchivedRefundTransaction> archivedRefunds);

    @AfterMapping
    default void afterMappingRefundList(@MappingTarget List<RefundRequestResource> refundList, List<ArchivedRefundTransaction> archivedRefunds) {

        Map<String, List<RefundRequestResource>> refundRecordResourceMap = refundList.stream()
                .collect(Collectors.groupingBy(RefundRequestResource::getRefundRequestId));
        List<RefundRequestResource> targetModified = new ArrayList<RefundRequestResource>();

        for (Map.Entry<String, List<RefundRequestResource>> entry : refundRecordResourceMap.entrySet()) {
            RefundRequestResource refundRequestResourceByExcnId = entry.getValue().get(0);
            for (RefundRequestResource refundRequestResource : entry.getValue()) {

                if (refundRequestResource.getPaymentAllocations() != null && refundRequestResource.getPaymentAllocations().size() > 0) {
                    Set<PaymentAllocationResource> paymentAllocationResourceSet = new HashSet<>();
                    paymentAllocationResourceSet.addAll(refundRequestResourceByExcnId.getPaymentAllocations());
                    paymentAllocationResourceSet.addAll(refundRequestResource.getPaymentAllocations());
                    refundRequestResourceByExcnId.setPaymentAllocations(paymentAllocationResourceSet);
                }

            }
            targetModified.add(refundRequestResourceByExcnId);
        }
        refundList.clear();
        refundList.addAll(targetModified);
    }
    List<MisappliedPaymentRequestResource> mapArchivedMisappliedPaymentsToMisappliedPaymentRequestResources(List<ArchivedMisappliedPayment> archivedMisappliedPayments);

    @Mappings({
            @Mapping(target = "createdBy" , ignore = true),
            @Mapping(target = "approvedBy" , ignore = true),
            @Mapping(target="tmsTicketNumber", source="ticketNumber"),
            @Mapping(target = "reason", ignore = true),
            @Mapping(target = "originalDepositTransactionId", source="transactionId")})
    MisappliedPaymentRequestResource mapArchivedMisappliedPaymentToMisappliedPaymentRequestResource(ArchivedMisappliedPayment archivedMisappliedPaymentException)  ;

    @AfterMapping
    default void afterMappingArchivedMisappliedPayment(@MappingTarget List<MisappliedPaymentRequestResource> target, List<ArchivedMisappliedPayment> source){
        for(int i=0; i<source.size(); i++) {
            ArchivedMisappliedPayment archivedMisappliedPayment = source.get(i);
            MisappliedPaymentRequestResource mappedMisappliedPayment = target.get(i);

            NameResource createdBy = new NameResource(null,null,null,
                    !ObjectUtils.isEmpty(archivedMisappliedPayment.getCreatedBy())?archivedMisappliedPayment.getCreatedBy():null);
            UserResource createdByUser = new UserResource();
            createdByUser.setName(createdBy);

            NameResource approvedBy = new NameResource(null,null,null,
                    !ObjectUtils.isEmpty(archivedMisappliedPayment.getApprover())?archivedMisappliedPayment.getApprover():null);
            UserResource approvedByUser = new UserResource();
            approvedByUser.setName(approvedBy);

            mappedMisappliedPayment.setCreatedBy(createdByUser);
            mappedMisappliedPayment.setApprovedBy(approvedByUser);

            Set<PaymentAllocationResource> paResourceSet = new HashSet<>();

            PaymentAllocationResource paResource = PaymentAllocationResource.builder().billerInstance(archivedMisappliedPayment.getBillerNotificationId() == null ? null : String.valueOf(archivedMisappliedPayment.getBillerNotificationId()))
                    .billingAccountNumber(archivedMisappliedPayment.getAccountNumber()).spectrumCoreDivisionId(archivedMisappliedPayment.getSpcDivisionId())
                    .adjustmentType(AdjustmentTypeResource.MISAPPLIED_PAYMENT).amount(archivedMisappliedPayment.getAmount()).build();

            paResourceSet.add(paResource);

            mappedMisappliedPayment.setPaymentAllocations(paResourceSet);
        }
    }

    @Mapping(target = "depositTransactionId", source = "transactionId")
    @Mapping(target = "peCreatedDate", source = "peCreatedAt")
    @Mapping(target = "chargebackStatus", source = "chargebackEventType")
    ChargebackRecordResource mapArchivedChargebackToChargebackRecordResource(ArchivedChargeback archivedChargebackPaymentException);

    @AfterMapping
    default void afterMappingArchivedChargebackToChargebackRecordResource(@MappingTarget ChargebackRecordResource target,
                                                                          ArchivedChargeback source){
        PaymentAllocationResource allocation = PaymentAllocationResource.builder().adjustmentType(AdjustmentTypeResource.CHARGEBACK)
                .spectrumCoreDivisionId(source.getSpcDivisionId()).billingAccountNumber(source.getAccountNumber())
                .amount(source.getChargebackAmount()).originalAmount(source.getAmount()).build();

        target.setPaymentAllocations(Set.of(allocation));
    }

    List<ChargebackRecordResource> mapArchivedChargebackListToChargebackRecordResourceList(List<ArchivedChargeback> archivedChargebackPaymentExceptions);

    @AfterMapping
    default void afterMappingArchivedChargeback(@MappingTarget List<ChargebackRecordResource> target, List<ArchivedChargeback> source) {
        Map<Long, ChargebackRecordResource> mappedChargebackEventsCombined = new HashMap<>();
        for (int i = 0; i < source.size(); i++) {
            ArchivedChargeback archivedChargeback = source.get(i);
            ChargebackRecordResource mappedChargeback = target.get(i);

            ChargebackEventResource event = new ChargebackEventResource();
            event.setEventType(ChargebackEventTypeResource.fromValue(archivedChargeback.getEventType()));
            event.setTimestamp(archivedChargeback.getPeCreatedAt());
            event.setTransactionId(archivedChargeback.getCpsTransactionId());
            event.setChargebackFileId(archivedChargeback.getChargebackFileName());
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
        sortedChargebacks.sort((e1, e2) -> e2.getChargebackDate().compareTo(e1.getChargebackDate()));
        target.clear();
        target.addAll(sortedChargebacks);
    }

    @Mapping(target = "originalDepositTransactionId", source = "transId")
    ReturnRecordResource mapArchivedReturnPaymentExceptionViewToReturnRecordResource(ArchivedReturnedTransaction archivedReturn);
    @AfterMapping
    default void afterMappingReturn(@MappingTarget ReturnRecordResource target, ArchivedReturnedTransaction source){
        PaymentAllocationResource pymtAlloc = PaymentAllocationResource.builder().build();
        pymtAlloc.setAmount(source.getReturnAmountDue());
        pymtAlloc.setBillingAccountNumber(source.getAccountNum());
        pymtAlloc.setSpectrumCoreDivisionId(source.getSpcDvsnId());
        pymtAlloc.setAdjustmentType(AdjustmentTypeResource.RETURN);
        target.setPaymentAllocations(Set.of(pymtAlloc));

    }
    List<ReturnRecordResource> mapArchivedReturnPaymentExceptionviewListToReturnRecordResourceList(List<ArchivedReturnedTransaction> archviedReturns);
    @AfterMapping
    default void afterMappingReturn(@MappingTarget List<ReturnRecordResource> target, List<ArchivedReturnedTransaction> source) {
        // Mapping the events related to a return to be under the return.
        Map<String, List<ReturnRecordResource>> returnRecordResourceMap = target.stream()
                .collect(Collectors.groupingBy(ReturnRecordResource::getExcnId));
        List<ReturnRecordResource> targetModified = new ArrayList<ReturnRecordResource>();
        for(Map.Entry<String, List<ReturnRecordResource>> entry: returnRecordResourceMap.entrySet()) {
            List<ReturnRecordResource> returnRecordResourceForExcn = entry.getValue();
            ReturnRecordResource returnRecordResourceNew = returnRecordResourceForExcn.get(0);
            List<ReturnEventResource> returnEventsNew = new ArrayList<ReturnEventResource>();
            for(ReturnRecordResource returnRecordResource : returnRecordResourceForExcn){
                ReturnEventResource returnEventResource = new ReturnEventResource();
                returnEventResource.setReturnReason(returnRecordResource.getReasonCode());
                returnEventResource.setReturnStatus(returnRecordResource.getReturnStatus());
                returnEventResource.setReturnFileName(returnEventResource.getReturnFileName());
                returnEventResource.setFeeAmountCollected(returnRecordResource.getFeeAmountCollected());
                returnEventResource.setReturnAmountCollected(returnRecordResource.getReturnAmountCollected());
                // Created is set as updated intentionally, as from the view the events date are matching to updated date as of now.
                returnEventResource.setCreatedAt(returnRecordResource.getUpdatedAt());
                returnEventsNew.add(returnEventResource);
            }
            returnRecordResourceNew.setReturnEvents(returnEventsNew);
            targetModified.add(returnRecordResourceNew);
        }
        target.clear();
        target.addAll(targetModified);
    }
    default UserResource mapUserToUserResource(String userName, String UserId) {
        UserResource userResource = new UserResource();
        userResource.setName(new NameResource(null, null, null, userName));
        userResource.setUserId(UserId);
        return userResource;

    }
    default ChargebackStatusResource mapChargebackStatusToChargebackStatusResource(String chargebackStatus) {
        if (chargebackStatus == null || chargebackStatus.trim().isEmpty()) {
            return null;
        }
        ChargebackStatusResource chargebackStatusResource = ChargebackStatusResource.fromValue(chargebackStatus);
        return chargebackStatusResource;
    }
}
