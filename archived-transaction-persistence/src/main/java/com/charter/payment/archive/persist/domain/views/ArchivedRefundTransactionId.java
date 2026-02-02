package com.charter.payment.archive.persist.domain.views;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArchivedRefundTransactionId implements Serializable {

    private String refundRequestId;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ArchivedRefundTransactionId id = (ArchivedRefundTransactionId) o;
        return  Objects.equals(refundRequestId, id.refundRequestId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(refundRequestId);
    }
}
