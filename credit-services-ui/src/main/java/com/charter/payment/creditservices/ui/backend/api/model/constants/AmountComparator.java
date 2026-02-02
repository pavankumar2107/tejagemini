package com.charter.payment.creditservices.ui.backend.api.model.constants;

import com.charter.payment.common.exception.ValidationException;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * AmountComparator
 */
public enum AmountComparator {
    EQUALS("equals"),
    BETWEEN("between"),
    LESS_THAN("less-than"),
    GREATER_THAN("greater-than");

    private final String s;
    AmountComparator(String s) {
        this.s = s;
    }

    boolean is(String value) { return s.toUpperCase().equals(value.toUpperCase()); }

    public static AmountComparator fromResource(String s) {
        if (s == null) return null;

        return Arrays.stream(values()).filter(
                v -> v.is(s)
        ).findFirst().orElseThrow(() ->
            new ValidationException("Unrecognized amount comparison value: " + s)
        );
    }

    public boolean evaluate(BigDecimal amount1, BigDecimal amount2, BigDecimal userSpecified) {
        if (amount1 == null) return false;
        if (userSpecified == null) return false;

        switch (this) {
            case EQUALS:
                return userSpecified.compareTo(amount1) == 0;
            case BETWEEN:
                return amount2 != null && (userSpecified.compareTo(amount1) > 0 && userSpecified.compareTo(amount2) < 0);
            case LESS_THAN:
                return userSpecified.compareTo(amount1) < 0;
            case GREATER_THAN:
                return userSpecified.compareTo(amount1) > 0;
            default:
                return false;
        }
    }

    @Override
    public String toString() {
        return name();
    }
}
