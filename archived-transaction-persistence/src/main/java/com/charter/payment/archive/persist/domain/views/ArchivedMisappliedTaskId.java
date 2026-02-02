package com.charter.payment.archive.persist.domain.views;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Data
@NoArgsConstructor
public class ArchivedMisappliedTaskId implements Serializable {
    private String originalDepositTransId;
    private String ticketNumber;
    private BigDecimal amount;
    private String excnId;

    public ArchivedMisappliedTaskId(String originalDepositTransId, String ticketNumber, BigDecimal amount, String excnId) {
        this.originalDepositTransId = originalDepositTransId;
        this.ticketNumber = ticketNumber;
        this.amount = amount;
        this.excnId = excnId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ArchivedMisappliedTaskId that = (ArchivedMisappliedTaskId) o;
        return Objects.equals(originalDepositTransId, that.originalDepositTransId) && Objects.equals(ticketNumber, that.ticketNumber)
                && Objects.equals(amount, that.amount) && Objects.equals(excnId, that.excnId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(originalDepositTransId, ticketNumber, amount, excnId);
    }
}
