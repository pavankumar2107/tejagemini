package com.charter.payment.archive.persist.domain;

import com.charter.payment.domain.trans.PaymentTransactionStatus;
import com.charter.payment.domain.trans.PaymentTransactionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.springframework.util.ObjectUtils.isEmpty;

@Getter
public class ArchivedFDPOTPPaymentTransactionSearch extends Search<ArchivedFDPOTPTransaction>{

    private final UUID uuid = UUID.randomUUID();

    private final boolean onlyDeposits;
    private final String billingAccountNumber;
    private final String spcDivisionId;
    private final Long soloAccountNumber;
    private final String spmId;
    private final AmountQuery amountQuery;
    private final LocalDateTime minDateTime;
    private final LocalDateTime maxDateTime;
    private final PaymentTransactionType transactionType;
    private final List<PaymentMethodType> pmTypes;
    private final boolean pmTypesIncludeEmpty;
    private final String providerRefTransId;
    private final String authTransactionId;
    private final String channel;
    private final String firstSix;
    private final String lastFour;
    private final List<PaymentTransactionStatus> statusList;
    private final Boolean invertStatus;
    private final String refundTransId;
    private final ArchivedTransactionType archivedTransactionType;
    private final String spsTransId;
    private final Map<String, SortDirection> sort;

    @Builder
    public ArchivedFDPOTPPaymentTransactionSearch(
            boolean onlyDeposits,
            Integer pageNumber,
            Integer pageSize,
            String billingAccountNumber,
            String spcDivisionId,
            Long soloAccountNumber,
            String spmId,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            BigDecimal amount,
            LocalDateTime minDateTime,
            LocalDateTime maxDateTime,
            PaymentTransactionType transactionType,
            List<PaymentMethodType> pmTypes,
            boolean pmTypesIncludeEmpty,
            String providerRefTransId,
            String authTransactionId,
            String channel,
            String firstSix,
            String lastFour,
            List<PaymentTransactionStatus> statusList,
            String refundTransId,
            ArchivedTransactionType archivedTransactionType,
            String spsTransId,
            Boolean invertStatus,
            Map<String, SortDirection> sort
    )
    {
        this.onlyDeposits = onlyDeposits;
        this.sort = sort;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.billingAccountNumber = billingAccountNumber;
        this.spcDivisionId = spcDivisionId;
        this.soloAccountNumber = soloAccountNumber;
        this.spmId = spmId;
        this.amountQuery = AmountQuery.from(minAmount, maxAmount, amount);
        this.minDateTime = minDateTime;
        this.maxDateTime = maxDateTime;
        this.transactionType = transactionType;
        this.pmTypes = pmTypes;
        this.pmTypesIncludeEmpty = pmTypesIncludeEmpty;
        this.providerRefTransId = providerRefTransId;
        this.authTransactionId = authTransactionId;
        this.channel = channel;
        this.firstSix = firstSix;
        this.lastFour = lastFour;
        this.statusList = statusList;
        this.invertStatus = invertStatus;
        this.refundTransId = refundTransId;
        this.spsTransId = spsTransId;

        if (archivedTransactionType == null) {
            this.archivedTransactionType = ArchivedTransactionType.ALL;
        } else {
            this.archivedTransactionType = archivedTransactionType;
        }

        this.paginated = !isEmpty(pageNumber) && !isEmpty(pageSize);

        validate();
        logSearch();
    }

    @Override
    public String toString() {
        return String.format(
                "Archived Payment Transaction Search (%s):" +
                        "\n\tAccount Number            : %s" +
                        "\n\tDivision Id               : %s" +
                        "\n\tSolo Account Number       : %s" +
                        "\n\tChannel                   : %s" +
                        "\n\tSPM ID                    : %s" +
                        "\n\tFirst Six                 : %s" +
                        "\n\tLast Four                 : %s" +
                        "\n\tPayment Transaction Type  : %s" +
                        "\n\tMinimum Receipt Date      : %s" +
                        "\n\tMaximum Receipt Date      : %s" +
                        "\n\tPayment Transaction Status: %s" +
                        "\n\tOnly Deposits             : %s" +
                        "\n\tPayment Method Types      : %s" +
                        "\n\tInclude Empty PmTypes     : %s" +
                        "\n\tAmount Query              : %s" +
                        "\n\tRefund Trans Id           : %s" +
                        "\n\tArchived Transaction Type : %s" +
                        "\n\tSPS Trans ID              : %s" +
                        "\n\tSort                      : %s",
                // =============================================
                uuid, billingAccountNumber, spcDivisionId, soloAccountNumber,
                channel, spmId, firstSix, lastFour, transactionType, minDateTime,
                maxDateTime, statusList, onlyDeposits, pmTypes, pmTypesIncludeEmpty, amountQuery,
                refundTransId, archivedTransactionType, spsTransId, sort
                // =============================================
        );
    }
}