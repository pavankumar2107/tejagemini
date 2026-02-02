package com.charter.payment.archive.persist.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
public class ArchivedMisappliedPaymentId implements Serializable {
    public ArchivedMisappliedPaymentId(String exceptionId, Long paymentAllocationId) {
        this.exceptionId = exceptionId;
        this.paymentAllocationId = paymentAllocationId;
        this.transactionId = transactionId;
    }

    private String exceptionId;

    private Long paymentAllocationId;

    private String transactionId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ArchivedMisappliedPaymentId that = (ArchivedMisappliedPaymentId) o;
        return exceptionId.equals(that.exceptionId) && paymentAllocationId.equals(that.paymentAllocationId)
                && transactionId.equals(that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(exceptionId, paymentAllocationId, transactionId);
    }
}
