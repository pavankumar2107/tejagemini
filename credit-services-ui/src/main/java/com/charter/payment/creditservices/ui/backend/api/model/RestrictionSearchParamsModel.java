package com.charter.payment.creditservices.ui.backend.api.model;

import com.charter.payment.creditservices.ui.backend.api.model.constants.PaymentMethodType;
import com.charter.payment.creditservices.ui.backend.api.model.constants.RestrictionReason;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
@Validated
public class RestrictionSearchParamsModel extends SearchParamsModel {
    private String restrictionId;
    private String spectrumCoreDivisionId;
    private String billingAccountNumber;

    private Boolean active;
    private PaymentMethodType type;
    private List<RestrictionReason> restrictionReasons;

    private LocalDate dateRangeTo;
    private LocalDate dateRangeFrom;
    private Boolean invert;
    private List<String> divisions;

    public RestrictionSearchParamsModel(
            String restrictionId,
            String spectrumCoreDivisionId,
            String billingAccountNumber,

            Boolean active,
            PaymentMethodType type,
            List<RestrictionReason> restrictionReasons,

            LocalDate dateRangeTo,
            LocalDate dateRangeFrom,
            List<String> divisions,
            Boolean invert
    ) {
        log.info(
          "\n======================================" +
          "\n New Restriction Search:" +
          "\n\tRestriction ID:          : {}" +
          "\n\tSpectrum Core Division ID: {}" +
          "\n\tBilling Account Number   : {}" +
          "\n\tActive Only              : {}" +
          "\n\tPayment Method Type      : {}" +
          "\n\tRestriction Reasons      : {}" +
          "\n\tDate Range To            : {}" +
          "\n\tDate Range From          : {}" +
          "\n\tDivisions                : {}" +
          "\n\tInvert                   : {}" +
          "\n======================================",
          restrictionId, spectrumCoreDivisionId, billingAccountNumber, active,
          type, restrictionReasons, dateRangeTo, dateRangeFrom, divisions, invert
        );

        this.restrictionId = restrictionId;
        this.spectrumCoreDivisionId = spectrumCoreDivisionId;
        this.billingAccountNumber = billingAccountNumber;
        this.active = active;
        this.type = type;
        this.restrictionReasons = restrictionReasons;
        this.dateRangeTo = dateRangeTo;
        this.dateRangeFrom = dateRangeFrom;
        this.divisions = divisions;
        this.invert = invert;
    }
}
