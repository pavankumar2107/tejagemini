package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ReturnStatus;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ReturnType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ReturnExportModel {
    /*
    -	DIV ID
    -	Acct #
    -	Biller
    -	SPS TX ID
    -   Sequence Number
    -	Return Date
    -   Forte Received Date
    -	Return Amount
    -   Return Fee
    -	Payment Method
    o	Name
    o	Type (CC / EFT)
    o	Last Four
    -   Reason Code Type
    -   Reason Code
    -   Reason Code Description
    -	Status
     */

    private String divisionId;
    private String billingAccountNumber;
    private String billerInstanceId;
    private String spsTransId;
    private String sequenceNumber;
    private LocalDate returnDate;
    private String forteReceivedDate;
    private BigDecimal returnAmount;
    private BigDecimal returnFee;
    private String paymentMethodName;
    private String paymentMethodType;
    private String paymentMethodLast4;
    private ReturnType reasonCodeType;
    private String reasonCode;
    private String reasonCodeDescription;
    private ReturnStatus status;

    public String toString() {
        StringBuilder toString = new StringBuilder();
        toString
                .append(divisionId).append(',')
                .append("\"=\"\"").append(billingAccountNumber).append("\"\"\"").append(',')
                .append(billerInstanceId).append(',')
                .append(spsTransId).append(',')
                .append(sequenceNumber).append(',')
                .append(returnDate).append(',')
                .append(forteReceivedDate).append(',')
                .append(returnAmount).append(',')
                .append(returnFee).append(',')
                .append(paymentMethodName).append(',')
                .append(paymentMethodType).append(',')
                .append(paymentMethodLast4).append(',')
                .append(reasonCodeType).append(',')
                .append(reasonCode).append(',')
                .append(reasonCodeDescription).append(',')
                .append(status).append(',');

        return toString.toString();
    }
}
