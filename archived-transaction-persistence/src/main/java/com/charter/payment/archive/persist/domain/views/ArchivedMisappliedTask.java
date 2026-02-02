package com.charter.payment.archive.persist.domain.views;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="V_CSUI_APP_MISAPPLIED_MYTASK")
@IdClass(ArchivedMisappliedTaskId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class ArchivedMisappliedTask {

    @Id
    @Column(name="ORIGINAL_DEPOSIT_TRANS_ID", nullable = true)
    private String originalDepositTransId;

    @Column(name="EXCN_ID", nullable = true)
    private String excnId;

    @Id
    @Column(name="TICKET_NUMBER", nullable = true)
    private String ticketNumber;

    @Id
    @Column(name="AMOUNT", nullable = true)
    private BigDecimal amount;

    @Column(name="CREATED_AT", nullable = true)
    private LocalDateTime createdAt;

    @Column(name="COMBINED_NAME", nullable = true)
    private String combinedName;

    @Column(name="STATUS", nullable = true)
    private String status;

    @Column(name="USER_ID", nullable = true)
    private String userId;

    @Column(name="PURGE_FLAG", nullable = true)
    private Boolean purgeFlag;

    @Column(name="SRC", nullable = true)
    private String src;

    @Column(name="TOTAL_AMT", nullable = false)
    private BigDecimal totalAmt;
}
