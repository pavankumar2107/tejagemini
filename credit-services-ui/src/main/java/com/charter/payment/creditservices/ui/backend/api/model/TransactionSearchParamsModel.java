package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.AmountComparator;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.TransactionType;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import com.charter.payment.creditservices.ui.backend.bl.service.client.transquery.resource.PaymentTransactionStatusResource;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
@Validated
public class TransactionSearchParamsModel extends SearchParamsModel {
    private String spectrumCoreDivisionId;
    private String billingAccountNumber;
    private String providerRefTransid;
    private String spsTransId;
    private String refundTransId;
    private LocalDate dateRangeTo;
    private LocalDate dateRangeFrom;
    private BigDecimal amount;
    private BigDecimal amountRangeTo;
    private AmountComparator amountComparator;
    private String last4;
    private String CCFirst6;
    private List<PaymentMethodType> paymentMethodType;
    private TransactionType transactionType;
    private List<PaymentTransactionStatusResource> statusList;
    private Boolean invertStatus;
    private List<String> sortBy;
    private List<String> sortDirection;
    private DivisionUtility.DivisionQueryDetails divisionQueryDetails;

    public TransactionSearchParamsModel(
            String spectrumCoreDivisionId,
            String billingAccountNumber,
            String providerRefTransid,
            String spsTransId,
            String refundTransId,
            LocalDate dateRangeTo,
            LocalDate dateRangeFrom,
            @Min(0) BigDecimal amount,
            @Min(0) BigDecimal amountRangeTo,
            AmountComparator amountComparator,
            @Pattern(regexp = "\\d{4}") String last4,
            @Pattern(regexp = "\\d{6}") String CCFirst6,
            List<PaymentMethodType> paymentMethodType, // EFT or CC
            TransactionType transactionType, // FDP_OTP or RECURRING
            List<PaymentTransactionStatusResource> statusList,
            Boolean invertStatus,
            List<String> sortBy,
            List<String> sortDirection,
            DivisionUtility.DivisionQueryDetails divisionQueryDetails
    ) {
        log.info(
          "\n======================================" +
          "\n New Transaction Search:" +
          "\n\tSpectrum Core Division ID: {}" +
          "\n\tBilling Account Number   : {}" +
          "\n\tProvider Ref TX ID       : {}" +
          "\n\tSPS TX ID                : {}" +
          "\n\tRefund TX ID             : {}" +
          "\n\tDate Range To            : {}" +
          "\n\tDate Range From          : {}" +
          "\n\tAmount                   : {}" +
          "\n\tAmount Range To          : {}" +
          "\n\tAmount Comparator        : {}" +
          "\n\tLast Four                : {}" +
          "\n\tCC First Six             : {}" +
          "\n\tPaymentMethod Type       : {}" +
          "\n\tTransaction Type         : {}" +
          "\n\tStatus                   : {}" +
          "\n\tInvert Status            : {}" +
          "\n\tSort By                  : {}" +
          "\n\tSort Direction           : {}" +
          "\n\tDivision Query Details   : {}" +
          "\n======================================",
          spectrumCoreDivisionId, billingAccountNumber, providerRefTransid,
          spsTransId, refundTransId, dateRangeTo, dateRangeFrom, amount, amountRangeTo,
          amountComparator, last4, CCFirst6,
          paymentMethodType, transactionType, statusList, invertStatus, sortBy, sortDirection,
          divisionQueryDetails
        );

        this.spectrumCoreDivisionId = spectrumCoreDivisionId;
        this.billingAccountNumber = billingAccountNumber;
        this.providerRefTransid = providerRefTransid;
        this.spsTransId = spsTransId;
        this.refundTransId = refundTransId;
        this.dateRangeTo = dateRangeTo;
        this.dateRangeFrom = dateRangeFrom;
        this.amount = amount;
        this.amountRangeTo = amountRangeTo;
        this.amountComparator = amountComparator;
        this.last4 = last4;
        this.CCFirst6 = CCFirst6;
        this.paymentMethodType = paymentMethodType;
        this.transactionType = transactionType;
        this.statusList = statusList;
        this.invertStatus = invertStatus;
        this.sortBy = sortBy;
        this.sortDirection = sortDirection;
        this.divisionQueryDetails = divisionQueryDetails;
    }

    public List<PaymentMethodType> getPaymentMethodType() {
        // TQ includes all PM types when it is not specified
        return paymentMethodType.contains(PaymentMethodType.ALL) ? null : paymentMethodType;
    }
}
