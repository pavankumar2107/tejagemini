package com.charter.payment.creditservices.ui.backend.api.model;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionExportModel {

    private String divisionId;
    private String billingAccountNumber;
    private String billerInstanceId;
    private String spsTransId;
    private LocalDate paymentDate;
    private BigDecimal paymentAmount;
    private String paymentMethodName;
    private String paymentMethodType;
    private String paymentMethodLast4;
    private String providerRefTransId;

    private String CCAuthCode = "N/A";
    private String CCAuthToken = "N/A";
    private String CCType = "N/A";

    private String status;
    private String channel;

    private String identityGuid = "null";
    private String preferredUsername = "null";
    private String ipAddress = "null";
    private String deviceFingerPrint = "null";
    private String deviceId = "null";

    public String toString() {
        StringBuilder toString = new StringBuilder();
        toString
                .append(divisionId).append(',')
                .append("\"=\"\"").append(billingAccountNumber).append("\"\"\"").append(',')
                .append(billerInstanceId).append(',')
                .append(spsTransId).append(',')
                .append(paymentDate).append(',')
                .append(paymentAmount).append(',')
                .append(paymentMethodName).append(',')
                .append(paymentMethodType).append(',')
                .append(paymentMethodLast4).append(',')

                .append(CCAuthCode).append(',')
                .append(CCAuthToken).append(',')
                .append(CCType).append(',')

                .append(status).append(',')
                .append(channel).append(',')
                .append(providerRefTransId).append(',')

                .append(identityGuid).append(',')
                .append(preferredUsername).append(',')
                .append(ipAddress).append(',')
                .append(deviceFingerPrint).append(',')
                .append(deviceId);

        return toString.toString();
    }
}