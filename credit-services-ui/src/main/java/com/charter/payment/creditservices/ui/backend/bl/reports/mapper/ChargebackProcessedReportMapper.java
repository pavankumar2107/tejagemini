package com.charter.payment.creditservices.ui.backend.bl.reports.mapper;

import com.charter.payment.common.exception.ValidationException;
import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackEventType;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.util.ObjectUtils.isEmpty;

public class ChargebackProcessedReportMapper {
    public List<String> map(List<PaymentExceptionTransactionModel> transactions, String chargebackFileId) {

        List<String> results = new ArrayList<>();

        for (PaymentExceptionTransactionModel row : transactions) {
            List<AllocationModel> allocations = row.getPaymentException().getAllocations();

            if (row.getPaymentException() instanceof CreditCardChargebackModel) {
                CreditCardChargebackModel chargeback = (CreditCardChargebackModel) row.getPaymentException();

                List<CreditCardChargebackEventModel> events = chargeback.getEvents().stream().filter(e -> chargebackFileId.equals(e.getChargebackFileId())).collect(Collectors.toList());

                events.forEach(chargebackEvent -> {
                    ChargebackProcessedRecordModel processedRecord = new ChargebackProcessedRecordModel();
                    processedRecord.setSource(chargeback.getSource());
                    processedRecord.setType("CHARGEBACK");

                    processedRecord.setStatus(chargeback.getChargebackStatus().toString());
                    processedRecord.setResult(!isEmpty(chargeback.getChargebackResult()) ? chargeback.getChargebackResult().toString() : "N/A");

                    processedRecord.setPaymentExceptionId(chargeback.getChargebackId());

                    processedRecord.setEventId(chargebackEvent.getChargebackEventId());
                    processedRecord.setEventType(chargebackEvent.getChargebackEventType().toString());

                    CreditCardModel pm = (CreditCardModel) row.getTransaction().getPaymentTransaction().getPayment().getPaymentMethodInfo();
                    processedRecord.setAuthTransactionId(pm.getCardAuth().getAuthTransId());
                    processedRecord.setDepositTransactionId(chargeback.getOriginalTransId());

                    processedRecord.setAccountNumber(pm.getCardLastFour().replaceAll("[A-Z]", "X"));

                    processedRecord.setChargebackAmount(chargeback.getChargebackAmount());

                    processedRecord.setDepositAmount(row.getTransaction().getPaymentTransaction().getAmount());

                    processedRecord.setSequenceNumber(chargeback.getSequenceNumber());
                    processedRecord.setChargebackDate(chargeback.getChargebackInitiatedDate());
                    processedRecord.setDepositAmount(row.getTransaction().getPaymentTransaction().getAmount());
                    processedRecord.setDepositDate(row.getTransaction().getPaymentTransaction().getTimestamp().atZone(ZoneOffset.UTC).toLocalDate());

                    processedRecord.setReasonCode(chargeback.getReasonCode().toString());

                    if (allocations.size() == 0) {
                        processedRecord.setDivionId("UNALLOCATED");
                        processedRecord.setBillingAccountNumber("UNALLOCATED");
                        processedRecord.setBiller("UNALLOCATED");
                        results.add(processedRecord.toString());
                    } else {
                        for (AllocationModel allocation : allocations) {
                            processedRecord.setDivionId(allocation.getScDivId());
                            processedRecord.setBillingAccountNumber(allocation.getBan());
                            processedRecord.setBiller(allocation.getBillerInstanceId());
                            processedRecord.setChargebackAmount(allocation.getAmount());

                            if (ChargebackEventType.CHALLENGED_WON.equals(chargebackEvent.getChargebackEventType())) {
                                processedRecord.setChargebackAmount(processedRecord.getChargebackAmount().abs().negate());
                            }

                            results.add(processedRecord.toString());
                        }
                    }
                });

            } else if (row.getPaymentException() instanceof RefundModel) {
                RefundModel refund = (RefundModel) row.getPaymentException();
                RefundExceptionModel refundException = refund.getExceptions().stream().filter(ex -> ex.getRefundExceptionFileId().equals(chargebackFileId)).findFirst().orElse(null);

                if (refundException == null) {
                    throw new ValidationException("Unable to locate refundException for chargebackFileId: " + chargebackFileId);
                }

                for (AllocationModel allocation : allocations) {
                    ChargebackProcessedRecordModel processedRecord = new ChargebackProcessedRecordModel();
                    processedRecord.setSource(refundException.getSource());
                    processedRecord.setType("REFUND");

                    processedRecord.setStatus("FAILED");
                    processedRecord.setResult("N/A");

                    processedRecord.setPaymentExceptionId(refund.getRefundRequestId());

                    processedRecord.setEventId(refundException.getRefundExceptionId());
                    processedRecord.setEventType("FAILED_REFUND");

                    CreditCardModel pm = (CreditCardModel) row.getTransaction().getPaymentTransaction().getPayment().getPaymentMethodInfo();
                    processedRecord.setAuthTransactionId(pm.getCardAuth().getAuthTransId());
                    processedRecord.setDepositTransactionId(refund.getOriginalTransId());

                    processedRecord.setDivionId(allocation.getScDivId());
                    processedRecord.setBillingAccountNumber(allocation.getBan());
                    processedRecord.setBiller(allocation.getBillerInstanceId());

                    processedRecord.setAccountNumber(((CreditCardModel) row.getTransaction().getPaymentTransaction().getPayment().getPaymentMethodInfo()).getCardAuth().getAuthToken().replaceAll("[A-Z]", "X"));

                    processedRecord.setChargebackAmount(refund.getAmount());
                    processedRecord.setDepositAmount(row.getTransaction().getPaymentTransaction().getAmount());

                    processedRecord.setSequenceNumber("N/A");
                    processedRecord.setChargebackDate(refundException.getRefundAttemptSubmissionTimestamp().atZone(ZoneOffset.UTC).toLocalDate());
                    processedRecord.setDepositAmount(row.getTransaction().getPaymentTransaction().getAmount());
                    processedRecord.setDepositDate(row.getTransaction().getPaymentTransaction().getTimestamp().atZone(ZoneOffset.UTC).toLocalDate());

                    processedRecord.setReasonCode(refundException.getRefundExceptionCode().toString());
                    results.add(processedRecord.toString());
                }

            }
        }

        return results;
    }
}
