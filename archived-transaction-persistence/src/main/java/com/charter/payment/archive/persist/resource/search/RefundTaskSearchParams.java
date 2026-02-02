package com.charter.payment.archive.persist.resource.search;

import com.charter.payment.archive.persist.domain.PaymentExceptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefundTaskSearchParams {

    List<PaymentExceptionStatus> statuses;
    List<PaymentExceptionStatus> reversalStatuses;
    String userId;
    List<String> spcDivisionNumbers;
    Boolean invert;
    Boolean resolved;
    Boolean handledExternally;
    List<String> spsAllowedTableSources;
}
