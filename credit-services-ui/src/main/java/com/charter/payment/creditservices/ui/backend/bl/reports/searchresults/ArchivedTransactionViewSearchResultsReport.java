package com.charter.payment.creditservices.ui.backend.bl.reports.searchresults;

import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportMapper;
import com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.async.ArchivedTransactionViewSearchResultsReportAsync;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ArchivedTransactionViewSearchResultsReport extends SearchResultsReport {
    @Autowired
    public ArchivedTransactionViewSearchResultsReport(
            CreditServicesOps creditServicesOps,
            ReportMapper reportMapper,
            ArchivedTransactionViewSearchResultsReportAsync asyncHandler,
            CreditServicesUIBackendProperties properties
    ) {
        super(creditServicesOps, reportMapper, asyncHandler, properties);
    }

    public String getReportPath(String searchIdentifier) {
        return this.reportGenerationBasePath + "/search/" + searchIdentifier + ".csv";
    }
}

