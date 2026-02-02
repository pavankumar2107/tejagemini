package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackRepresentmentStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackResult;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackSource;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ChargebackExportModel {

    private ChargebackSource source;
    private String divisionId;
    private String billingAccountNumber;
    private String billerInstanceId;
    private String billerNotificationStatus;
    private String spsTransId;
    private String sequenceNum;
    private LocalDate dateInitiated;
    private LocalDate responseDueDate;
    private BigDecimal chargebackAmount;
    private BigDecimal paymentAmount;
    private String paymentMethodName;
    private String paymentMethodType;
    private String paymentMethodLast4;

    private String CCAuthCode = "N/A";
    private String CCAuthToken = "N/A";
    private String CCType = "N/A";

    private ChargebackStatus chargebackStatus;
    private ChargebackResult chargebackResult;
    private ChargebackRepresentmentStatus response;
    private String providerRefTransId;
    private String lastUpdatedBy;

    public String toString() {
        StringBuilder toString = new StringBuilder();
        toString
                .append(source).append(',')
                .append(divisionId).append(',')
                .append("\"=\"\"").append(billingAccountNumber).append("\"\"\"").append(',')
                .append(billerInstanceId).append(',')
                .append(billerNotificationStatus).append(',')
                .append(spsTransId).append(',')
                .append(sequenceNum).append(',')
                .append(dateInitiated).append(',')
                .append(responseDueDate).append(',')
                .append(chargebackAmount).append(',')
                .append(paymentAmount).append(',')
                .append(paymentMethodName).append(',')
                .append(paymentMethodType).append(',')
                .append(paymentMethodLast4).append(',')

                .append(CCAuthCode).append(',')
                .append(CCAuthToken).append(',')
                .append(CCType).append(',')
                
                .append(chargebackStatus).append(',')
                .append(chargebackResult).append(',')
                .append(response).append(',')
                .append(providerRefTransId).append(',')
                .append(lastUpdatedBy);

        return toString.toString();
    }
}
