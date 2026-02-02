package com.charter.payment.archive.persist.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
public class ArchivedRefundId implements Serializable {

    public ArchivedRefundId(String transactionId, String accountNumber, String originalDepositTransactionId) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.originalDepositTransactionId = originalDepositTransactionId;
    }

    private String transactionId;
    private String accountNumber;
    private String originalDepositTransactionId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ArchivedRefundId that = (ArchivedRefundId) o;
        return transactionId.equals(that.transactionId) && accountNumber.equals(that.accountNumber)
                && originalDepositTransactionId.equals(that.originalDepositTransactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId, accountNumber,originalDepositTransactionId);
    }
}
