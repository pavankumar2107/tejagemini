package com.charter.payment.archive.persist.domain.views;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArchivedRefundTaskId implements Serializable {

    private String originalDepositTransId;
    private String billingAccountNumber;
    private String spectrumCoreDivisionId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ArchivedRefundTaskId id = (ArchivedRefundTaskId) o;
        return Objects.equals(originalDepositTransId, id.originalDepositTransId)
                && Objects.equals(billingAccountNumber, id.billingAccountNumber) && Objects.equals(spectrumCoreDivisionId, id.spectrumCoreDivisionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(originalDepositTransId,
                billingAccountNumber, spectrumCoreDivisionId);
    }
}
