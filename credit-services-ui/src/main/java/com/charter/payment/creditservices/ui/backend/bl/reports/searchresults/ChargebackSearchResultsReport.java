package com.charter.payment.creditservices.ui.backend.bl.reports.searchresults;

import com.charter.payment.creditservices.ui.backend.api.model.*;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportMapper;
import com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.async.ChargebackSearchResultsReportAsync;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.File;
import java.time.Instant;
import java.util.List;

@Slf4j
@Component
public class ChargebackSearchResultsReport extends SearchResultsReport {
    @Autowired
    public ChargebackSearchResultsReport(CreditServicesOps creditServicesOps, ReportMapper reportMapper, ChargebackSearchResultsReportAsync asyncHandler, CreditServicesUIBackendProperties properties) {
        super(creditServicesOps, reportMapper, asyncHandler, properties);
    }

    public String getReportPath(String searchIdentifier) {
        return this.reportGenerationBasePath + "/search/" + searchIdentifier + ".csv";
    }
}
