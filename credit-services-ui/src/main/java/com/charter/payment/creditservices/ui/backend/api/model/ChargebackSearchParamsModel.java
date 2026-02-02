package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.ChargebackStatus;
import com.charter.payment.creditservices.ui.backend.bl.service.client.DivisionUtility;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
@Validated
public class ChargebackSearchParamsModel extends SearchParamsModel {
    private  DivisionUtility.DivisionQueryDetails  divisionQueryDetails;
    private String billingAccountNumber;
    private String spsTransId;
    private LocalDate dateRangeTo;
    private LocalDate dateRangeFrom;
    private String sequenceNumber;
    private String last4;
    private String CCFirst6;
    private ChargebackStatus status;
    private boolean isInquiry;
    private Boolean allocated;
    private String sortBy;
    private String sortDirection;
    private String providerRefTransId;

    public ChargebackSearchParamsModel(
            DivisionUtility.DivisionQueryDetails  divisionQueryDetails,
            String billingAccountNumber,
            String spsTransId,
            LocalDate dateRangeTo,
            LocalDate dateRangeFrom,
            String sequenceNumber,
            @Pattern(regexp = "\\d{4}") String last4,
            @Pattern(regexp = "\\d{6}") String CCFirst6,
            ChargebackStatus status,
            boolean isInquiry,
            Boolean allocated,
            String sortBy,
            String sortDirection,
            String providerRefTransId
    ) {
        log.info(
          "\n======================================" +
          "\n New Chargeback Search:" +
          "\n\tSpectrum Core Division ID: {}" +
          "\n\tBilling Account Number   : {}" +
          "\n\tSPS TX ID                : {}" +
          "\n\tDate Range To            : {}" +
          "\n\tDate Range From          : {}" +
          "\n\tSequence Number          : {}" +
          "\n\tLast Four                : {}" +
          "\n\tCC First Six             : {}" +
          "\n\tStatus                   : {}" +
          "\n\tIs Inquiry?              : {}" +
          "\n\tIs Allocated?            : {}" +
          "\n\tSort By                  : {}" +
          "\n\tSort Direction           : {}" +
          "\n\tProvider Tx Id           : {}" +
          "\n======================================",
                divisionQueryDetails, billingAccountNumber, spsTransId,
          dateRangeTo, dateRangeFrom, sequenceNumber, last4, CCFirst6, status, isInquiry, allocated,
          sortBy, sortDirection, providerRefTransId
        );

        this.divisionQueryDetails = divisionQueryDetails;
        this.billingAccountNumber = billingAccountNumber;
        this.spsTransId = spsTransId;
        this.dateRangeTo = dateRangeTo;
        this.dateRangeFrom = dateRangeFrom;
        this.sequenceNumber = sequenceNumber;
        this.last4 = last4;
        this.CCFirst6 = CCFirst6;
        this.status = status;
        this.isInquiry = isInquiry;
        this.allocated = allocated;
        this.sortBy = sortBy;
        this.sortDirection = sortDirection;
        this.providerRefTransId = providerRefTransId;
    }
}
