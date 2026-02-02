package com.charter.payment.archive.trans.query.api.config;

import com.charter.payment.archive.persist.domain.ArchivedFDPOTPRecurringTransaction;
import com.charter.payment.archive.trans.query.api.resources.transactions.PaymentTransactionResource;

import java.util.List;

public class ArchivePaymentTransactionUtils {
    public static void sortArchivedFDPOTPRecurringTransactions(List<PaymentTransactionResource> archivedTransactions, List<ArchivedFDPOTPRecurringTransaction> transactionSortOrder) {
        archivedTransactions.sort(
                (PaymentTransactionResource a, PaymentTransactionResource b) -> {
                    Long aId = -1L;
                    Long bId = -1L;

                    for (int i = 0; i < transactionSortOrder.size(); i++) {
                        ArchivedFDPOTPRecurringTransaction transaction = transactionSortOrder.get(i);

                        if (aId.equals(-1L)) {
                            if (transaction.getTransactionId().equals(a.getTransactionId())) {
                                aId = transaction.getInternal_id();
                            }
                        }

                        if (bId.equals(-1L)) {
                            if (transaction.getTransactionId().equals(b.getTransactionId())) {
                                bId = transaction.getInternal_id();
                            }
                        }

                        if (!(aId.equals(-1L) || bId.equals(-1L))) {
                            break;
                        }
                    }

                    return aId.compareTo(bId);
                }
        );
    }
}
