package com.charter.payment.creditservices.ui.backend.api.model.constants;

public enum RestrictionReason {
    RETURN_REJECT_FIRST,
    RETURN_REJECT_SECOND_IN_6_MONTHS,
    RETURN_REJECT_THIRD_IN_6_MONTHS,
    RETURN_REJECT_3X_MRR,
    CHARGEBACK_THIRD_IN_6_MONTHS,
    SUSPECTED_FRAUD,
	AUTOMATED_SUSPECTED_FRAUD,
    ALL
}
