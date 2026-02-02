package com.charter.payment.creditservices.ui.backend.bl.reports;

import com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
@Data
@Slf4j
@Component
public class ReportGenerator {
    private final ChargebacksProcessedReport chargebacksProcessedReport;
    private final ChargebackSearchResultsReport chargebackSearchResultsReport;
    private final ReturnSearchResultsReport returnSearchResultsReport;
    private final TransactionSearchResultsReport transactionSearchResultsReport;
    private final ArchivedTransactionSearchResultsReport archivedTransactionSearchResultsReport;
    private final ArchivedTransactionViewSearchResultsReport archivedTransactionViewSearchResultsReport;

    @Autowired
    public ReportGenerator(
            ChargebacksProcessedReport chargebacksProcessedReport,
            ChargebackSearchResultsReport chargebackSearchResultsReport,
            ReturnSearchResultsReport returnSearchResultsReport,
            TransactionSearchResultsReport transactionSearchResultsReport,
            ArchivedTransactionSearchResultsReport archivedTransactionSearchResultsReport,
            ArchivedTransactionViewSearchResultsReport archivedTransactionViewSearchResultsReport) {
        this.chargebacksProcessedReport = chargebacksProcessedReport;
        this.chargebackSearchResultsReport = chargebackSearchResultsReport;
        this.returnSearchResultsReport = returnSearchResultsReport;
        this.transactionSearchResultsReport = transactionSearchResultsReport;
        this.archivedTransactionSearchResultsReport = archivedTransactionSearchResultsReport;
        this.archivedTransactionViewSearchResultsReport = archivedTransactionViewSearchResultsReport;
    }
}