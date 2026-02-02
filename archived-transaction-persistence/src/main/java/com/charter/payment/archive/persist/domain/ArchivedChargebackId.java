package com.charter.payment.archive.persist.domain;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Data
@NoArgsConstructor
public class ArchivedChargebackId implements Serializable {


    private String cpsTransactionId;

    private String transactionId;

    private String eventType;

    public ArchivedChargebackId(String billerNotificationId,String cpsTransactionId,String transactionId, String eventType){
        this.cpsTransactionId=cpsTransactionId;
        this.transactionId=transactionId;
        this.eventType=eventType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ArchivedChargebackId that = (ArchivedChargebackId) o;
        return cpsTransactionId.equals(that.cpsTransactionId) && transactionId.equals(that.transactionId)
                && eventType.equals(that.eventType);
    }

    @Override
    public int hashCode() {
        return Objects.hash( cpsTransactionId, transactionId,eventType);
    }
}
