package com.charter.payment.archive.persist.domain.views;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArchivedReturnedTransactionId implements Serializable {
    private String excnId;
    private Long originalDepositId;
    private String returnStatus;
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ArchivedReturnedTransactionId id = (ArchivedReturnedTransactionId) o;
        return Objects.equals(excnId, id.excnId) && Objects.equals(originalDepositId, id.originalDepositId)
                && Objects.equals(returnStatus, id.returnStatus);
    }

    @Override
    public int hashCode() {
        return Objects.hash(excnId, originalDepositId,returnStatus);
    }
}
