package com.charter.payment.archive.persist.repository.impl;

import com.charter.payment.archive.persist.domain.AmountQuery;
import com.charter.payment.archive.persist.exception.PersistValidationException;
import com.charter.payment.domain.trans.PaymentTransactionStatus;

import java.util.Arrays;
import java.util.List;

import static org.springframework.util.ObjectUtils.isEmpty;

public class QueryBuilderUtils {
    static String buildAmountString(AmountQuery amountQuery, boolean addAmount){
        String amountString = "";

        if (addAmount) {
            AmountQuery.AmountType amountType = amountQuery.getAmountType();
            if (amountType == AmountQuery.AmountType.BETWEEN) {
                amountString = "(T.AMOUNT >= :minAmount AND T.AMOUNT <= :maxAmount)";
            } else if (amountType == AmountQuery.AmountType.GREATER_THAN) {
                amountString = "T.AMOUNT > :minAmount";
            } else if (amountType == AmountQuery.AmountType.LESS_THAN) {
                amountString = "T.AMOUNT < :maxAmount";
            } else if (amountType == AmountQuery.AmountType.EQUAL) {
                amountString = "T.AMOUNT = :amount";
            } else {
                throw new PersistValidationException("Unknown AmountType: " + amountQuery.getAmountType());
            }
        }

        return amountString;
    }

    static boolean shouldAdd(Object o) { return !isEmpty(o); }

    static List<PaymentTransactionStatus> incompleteStatuses() {
        return Arrays.asList(
                PaymentTransactionStatus.PENDING,
                PaymentTransactionStatus.AUTHORIZED,
                PaymentTransactionStatus.PENDING_CHILDREN,
                PaymentTransactionStatus.SUBMITTED,
                PaymentTransactionStatus.PROVIDER,
                PaymentTransactionStatus.SUBMITTING
        );
    }
}
