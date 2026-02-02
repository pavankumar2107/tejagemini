package com.charter.payment.archive.persist.domain.views;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArchivedTransactionId implements Serializable {
    private String transId;
    private String allocAccountNum;
    private String allocSpcDvsnId;
}
