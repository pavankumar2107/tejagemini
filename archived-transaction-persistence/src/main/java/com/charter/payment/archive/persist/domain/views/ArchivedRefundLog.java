package com.charter.payment.archive.persist.domain.views;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@NamedStoredProcedureQuery(
        name = "sp_get_refund_txn_log_data",
        procedureName = "SPS_REPORTING.PKG_APP_CSUI_REFUND_DATA.sp_get_refund_txn_log_data",
        resultClasses = {ArchivedRefundLog.class},
        parameters = {
                @StoredProcedureParameter(name = "in_tbl_source", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "in_trans_id", type = String.class, mode = ParameterMode.IN),
                @StoredProcedureParameter(name = "out_refund_txn_log_cursor", type = void.class, mode = ParameterMode.REF_CURSOR)
        }
)
public class ArchivedRefundLog {

    @Id
    @Column(name = "REQ_LOG_ID")
    private BigDecimal reqLogId;

    @Column(name = "SPS_TBL_SOURCE")
    private String spsTblSource;

    @Column(name = "LOG_TYPE")
    private String logType;

    @Column(name = "NOTE")
    private String note;

    @Column(name = "REQUEST_LOG_ID")
    private String requestLogId;

    @Column(name = "REQ_LOG_TIMESTAMP")
    private Instant reqLogTimestamp;

    @Column(name = "APPLICATION_USER_ID")
    private String applicationUserId;

    @Column(name = "UPDATED_AT")
    private Instant updatedAt;

    @Column(name = "ASSOCIATED_ENTITY_ID")
    private String associatedEntityId;

    @Column(name = "rl_application_userid")
    private String rlApplicationUserid;

    @Column(name = "rl_application_user")
    private String rlApplicationUser;



}
