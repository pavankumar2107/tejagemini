package com.charter.payment.archive.trans.query.api.resources.transactions;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class ArchivedPaymentTransactionResource extends PaymentTransactionResource {
    private boolean hasChargebacks;
    private boolean hasRefunds;
    private boolean hasReturn;
    private boolean hasMisapplied;
}
