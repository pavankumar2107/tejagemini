package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackEventType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackReasonCode;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackSource;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ChargebackProcessedRecordModel {
    private FileSource source;
    private String type;
    private String result;
    private String status;
    private String paymentExceptionId;
    private String eventId;
    private String eventType;
    private String authTransactionId;
    private String depositTransactionId;
    private String divionId;
    private String billingAccountNumber;
    private String biller;
    private String accountNumber;
    private BigDecimal chargebackAmount;
    private BigDecimal depositAmount;
    private String sequenceNumber;
    private LocalDate chargebackDate;
    private LocalDate depositDate;
    private String reasonCode;

    public String toString() {
        StringBuilder toString = new StringBuilder();
        toString
                .append(source).append(',')
                .append(type).append(',')
                .append(status).append(',')
                .append(result).append(',')
                .append(paymentExceptionId).append(',')
                .append(eventId).append(',')
                .append(eventType).append(',')
                .append(authTransactionId).append(',')
                .append(depositTransactionId).append(',')
                .append(divionId).append(',')
                .append("\"=\"\"").append(billingAccountNumber).append("\"\"\"").append(',')
                .append(biller).append(',')
                .append(accountNumber).append(',')
                .append(chargebackAmount).append(',')
                .append(depositAmount).append(',')
                .append(sequenceNumber).append(',')
                .append(chargebackDate).append(',')
                .append(depositDate).append(',')
                .append(reasonCode);

        return toString.toString();
    }
}