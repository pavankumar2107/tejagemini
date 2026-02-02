package com.charter.payment.creditservices.ui.backend.bl.reports.searchresults.async;

import com.charter.payment.creditservices.ui.backend.api.model.SearchParamsModel;
import com.charter.payment.creditservices.ui.backend.bl.CreditServicesOps;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportGenerationStatus;
import com.charter.payment.creditservices.ui.backend.bl.reports.ReportMapper;
import com.charter.payment.creditservices.ui.backend.config.CreditServicesUIBackendProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
public abstract class SearchResultsReportAsync {
    protected final CreditServicesOps creditServicesOps;
    protected final ReportMapper reportMapper;

    protected final String reportGenerationBasePath;
    protected final String reportGenerationTemporaryFileSuffix;

    public SearchResultsReportAsync(CreditServicesOps creditServicesOps, ReportMapper reportMapper, CreditServicesUIBackendProperties properties) {
        this.creditServicesOps = creditServicesOps;
        this.reportMapper = reportMapper;
        this.reportGenerationBasePath = properties.getReportGenerationBasePath();
        this.reportGenerationTemporaryFileSuffix = properties.getReportGenerationTemporaryFileSuffix();
    }

    public abstract void createReport(File processedFile, File temporaryFile, SearchParamsModel searchParams);

    protected void buildCSVReport(File temporaryFile, File processedFile, String header, List<String> results) throws Exception {
        StringBuilder csv = new StringBuilder();
        csv.append(header).append("\r\n");

        for (String result : results) {
            csv.append(result).append("\r\n");
        }

        FileUtils.writeStringToFile(processedFile, csv.toString(), StandardCharsets.UTF_8);
        FileUtils.forceDelete(temporaryFile);
    }
}
