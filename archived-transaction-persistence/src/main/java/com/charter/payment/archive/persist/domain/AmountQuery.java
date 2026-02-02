package com.charter.payment.archive.persist.domain;

import com.charter.payment.archive.persist.exception.PersistValidationException;
import com.charter.payment.common.exception.ValidationException;
import lombok.Data;

import java.math.BigDecimal;

import static java.util.Objects.isNull;

/**
 * AmountQuery
 */
@Data
public class AmountQuery {
    private final AmountType amountType;
    private final BigDecimal amount1, amount2;

    public enum AmountType {
        LESS_THAN(false, true, false),
        BETWEEN(true, true, false),
        EQUAL(false, false, true),
        GREATER_THAN(true, false, false);

        public boolean hasMin() { return hasMin; }
        public boolean hasMax() { return hasMax; }
        public boolean hasEqual() { return hasEqual; }

        private final boolean hasMin, hasMax, hasEqual;
        AmountType(boolean hasMin, boolean hasMax, boolean hasEqual) {
            this.hasMin = hasMin; this.hasMax = hasMax; this.hasEqual = hasEqual;
        }
    }

    private AmountQuery(AmountType amountType, BigDecimal amount1, BigDecimal amount2) {
        boolean amt1Null = isNull(amount1), amt2Null = isNull(amount2);
        if (amt1Null && amt2Null) {
            throw new PersistValidationException("Amount query must have an amount defined");
        }

        if (amountType == AmountType.BETWEEN) {
            if (amt1Null || amt2Null) {
                throw new PersistValidationException("Amount BETWEEN query must have both amounts defined");
            }
        } else if (!amt1Null && !amt2Null) {
            throw new PersistValidationException("Amount " + amountType.name() + " query must have only one amount defined");
        }
        
        this.amountType = amountType;
        this.amount1 = amount1;
        this.amount2 = amount2;
    }

    // TODO: FIX THIS UGLINESS
    public static AmountQuery from(BigDecimal minAmount, BigDecimal maxAmount, BigDecimal amount) {
        boolean minDefined = !isNull(minAmount),
                maxDefined = !isNull(maxAmount),
                minOrMaxDefined = minDefined || maxDefined;

        if (!isNull(amount)) {
            if (minOrMaxDefined) {
                throw new ValidationException("amount cannot be defined alongside min/max amounts");
            } else {
                return amountEquals(amount);
            }
        }

        if (!minOrMaxDefined)
            return null;
        if (minDefined && maxDefined)
            return between(minAmount, maxAmount);
        if (minDefined)
            return greaterThan(minAmount);

        return lessThan(maxAmount);
    }

    public static AmountQuery between(BigDecimal amount1, BigDecimal amount2) { return new AmountQuery(AmountType.BETWEEN, amount1, amount2); }
    public static AmountQuery lessThan(BigDecimal amount) { return new AmountQuery(AmountType.LESS_THAN, null, amount); }
    public static AmountQuery greaterThan(BigDecimal amount) { return new AmountQuery(AmountType.GREATER_THAN, amount, null); }
    public static AmountQuery amountEquals(BigDecimal amount) { return new AmountQuery(AmountType.EQUAL, amount, null); }

    @Override
    public String toString() {
        switch (amountType) {
            case LESS_THAN:
                return String.format("Amount < %f", amount2);
            case BETWEEN:
                return String.format("%f <= Amount <= %f", amount1, amount2);
            case EQUAL:
                return String.format("Amount == %f", amount1);
            case GREATER_THAN:
                return String.format("Amount > %f", amount1);
        }

        return "";
    }
}
