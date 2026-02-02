package com.charter.payment.archive.persist.domain;

import lombok.Data;


import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Id;
import java.io.Serializable;

@Embeddable
@Data
public class FDPOTPCompositeID implements Serializable {

    @Column(name = "PYMT_ALLOCATION_ID", nullable = false)
    private Long paymentAllocationId;

    @Column(name = "TRANS_ID", nullable = false)
    private String transactionId;
}