package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.AmountComparator;
import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.ReturnStatus;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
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
public class ReturnSearchParamsModel extends SearchParamsModel {
    private DivisionUtility.DivisionQueryDetails  divisionQueryDetails;
    private String billingAccountNumber;
    private String spsTransId;
    private LocalDate dateRangeToCreated;
    private LocalDate dateRangeFromCreated;
    private BigDecimal amount;
    private BigDecimal amountRangeTo;
    private AmountComparator amountComparator;
    private String last4;
    private PaymentMethodType paymentMethodType;
    private List<ReturnStatus> status;
    private String reason;
    private String sortBy;
    private String sortDirection;

    public ReturnSearchParamsModel(
            DivisionUtility.DivisionQueryDetails  divisionQueryDetails,
            String billingAccountNumber,
            String spsTransId,
            LocalDate dateRangeToCreated,
            LocalDate dateRangeFromCreated,
            @Min(0) BigDecimal amount,
            @Min(0) BigDecimal amountRangeTo,
            AmountComparator amountComparator,
            @Pattern(regexp = "\\d{4}") String last4,
            PaymentMethodType paymentMethodType, // EFT or CC
            List<ReturnStatus> status,
            String reason,
            String sortBy,
            String sortDirection
    ) {
        log.info(
                "\n======================================" +
                        "\n New Return Search:" +
                        "\n\tSpectrum Core Division ID: {}" +
                        "\n\tBilling Account Number   : {}" +
                        "\n\tSPS TX ID                : {}" +
                        "\n\tDate Range To Created    : {}" +
                        "\n\tDate Range From Created  : {}" +
                        "\n\tAmount                   : {}" +
                        "\n\tAmount Range To          : {}" +
                        "\n\tAmount Comparator        : {}" +
                        "\n\tLast Four                : {}" +
                        "\n\tPaymentMethod Type       : {}" +
                        "\n\tStatus                   : {}" +
                        "\n\tReason                   : {}" +
                        "\n\tSort By                  : {}" +
                        "\n\tSort Direction           : {}" +
                        "\n======================================",
                divisionQueryDetails, billingAccountNumber, spsTransId,
                dateRangeToCreated, dateRangeFromCreated,
                amount, amountRangeTo,
                amountComparator, last4,
                paymentMethodType, status, reason,
                sortBy, sortDirection
        );

        this.divisionQueryDetails = divisionQueryDetails;
        this.billingAccountNumber = billingAccountNumber;
        this.spsTransId = spsTransId;
        this.dateRangeToCreated = dateRangeToCreated;
        this.dateRangeFromCreated = dateRangeFromCreated;
        this.amount = amount;
        this.amountRangeTo = amountRangeTo;
        this.amountComparator = amountComparator;
        this.last4 = last4;
        this.paymentMethodType = paymentMethodType;
        this.status = status;
        this.reason = reason;
        this.sortBy = sortBy;
        this.sortDirection = sortDirection;
    }
}
